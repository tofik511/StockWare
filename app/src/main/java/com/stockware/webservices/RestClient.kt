package com.stockware.webservices

import android.annotation.SuppressLint
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.Constants
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager


/*
* Retrofit will be defined here, HTTPlogging interceptor, BASE_API_URL etc
 */
class RestClient {
    companion object {
        private lateinit var retrofit: Retrofit
        private lateinit var REST_CLIENT: Api



        fun get(): Api {
            retrofit = Retrofit.Builder()
                .baseUrl(Constants.BASE_API_URL)
                .client(getUnsafeOkHttpClient())
//                .client(getOkHttpClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            REST_CLIENT = retrofit.create(Api::class.java)
            return REST_CLIENT
        }

       fun getUnsafeOkHttpClient(): OkHttpClient {
            try {
                // Create a trust manager that does not validate certificate chains
                val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                    override fun getAcceptedIssuers(): Array<out X509Certificate>? {
                        return arrayOf()
                    }
                    @SuppressLint("TrustAllX509TrustManager")
                    @Throws(CertificateException::class)
                    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {
                    }
                    @Throws(CertificateException::class)
                    override fun checkServerTrusted(
                        chain: Array<X509Certificate>,
                        authType: String
                    ) {
                    }
                })
                // Install the all-trusting trust manager
                val sslContext = SSLContext.getInstance("SSL")
                sslContext.init(null, trustAllCerts, java.security.SecureRandom())
                // Create an ssl socket factory with our all-trusting manager
                val sslSocketFactory = sslContext.socketFactory
                val logging = HttpLoggingInterceptor()
                // set your desired log level
                logging.level = HttpLoggingInterceptor.Level.BODY
                val builder = OkHttpClient.Builder()
                builder.connectTimeout(120, TimeUnit.SECONDS)
                builder.readTimeout(120, TimeUnit.SECONDS)
                builder.writeTimeout(120, TimeUnit.SECONDS)
                builder.addNetworkInterceptor(logging)
                builder.addInterceptor(object : Interceptor {
                    override fun intercept(chain: Interceptor.Chain): Response {
                        val original = chain.request()
                        // Request customization: add request headers
                        val requestBuilder = original.newBuilder()
                            .header("Authorization", ApplicationGlobal.sessionId)

                        val request = requestBuilder.build()
                        return chain.proceed(request)
                    }
                })

                builder.sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                builder.hostnameVerifier(HostnameVerifier { hostname, session -> true })
                return builder.build()
            } catch (e: Exception) {
                throw RuntimeException(e)
            }
        }
        fun getOkHttpClient(): OkHttpClient {
            val httpLoggingInterceptor = HttpLoggingInterceptor()
            httpLoggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
            val builder = OkHttpClient.Builder()
            builder.connectTimeout(120, TimeUnit.SECONDS)
            builder.readTimeout(120, TimeUnit.SECONDS)
            builder.addNetworkInterceptor(httpLoggingInterceptor)
            builder.addInterceptor { chain ->
                val request = chain.request()
                val header = request.newBuilder().header(
                    "Authorization",
                    ApplicationGlobal.sessionId
                )
                val build = header.build()
                chain.proceed(build)
            }
            return builder.build()
        }

        fun getRetrofitInstance(): Retrofit {
            return retrofit
        }
    }
}