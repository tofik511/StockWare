package com.stockware.fragments


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import com.stockware.R
import com.stockware.adapter.CommentsRecyclerAdapter
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoGetCommentsResponseItem
import com.stockware.webservices.PojoPostCommentResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.fragment_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


/*
    *This fragment is for comments
 */
class CommentsFragment : BaseRecyclerViewFragment() {

    var isApiHit = false
    var commentDone = false
    var adapter: CommentsRecyclerAdapter? = null
    val commentsList = ArrayList<PojoGetCommentsResponseItem>()
    override fun getLayout(): Int {
        return R.layout.fragment_recycler_view
    }

    override fun endMenuTextItemClicked() {

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        setToolbar(getString(R.string.comments), "", true)
        setMarginHorizontally(20)


        swipeRefresh.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
            getComments() // your code
            swipeRefresh.setRefreshing(false)
        })
        ivSendComment.setOnClickListener {
            if (!commentDone) {
                if (!CommonMethods.isNetworkConnected(requireContext())) {
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                } else if (etComment.text.toString().trim().isEmpty())
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.enterCommentMsg)
                    )
                else {
                    commentDone = true
                    val hashMap = HashMap<String, Any>()
                    hashMap["order_id"] = requireArguments().getInt(Constants.ORDER_ID)
                    hashMap["comment"] = etComment.text.toString().trim()
                    swipeRefresh.isRefreshing = true
                    RestClient.get().postComment(hashMap)
                        .enqueue(object : Callback<PojoPostCommentResponse> {
                            override fun onFailure(
                                call: Call<PojoPostCommentResponse>,
                                t: Throwable
                            ) {
                                swipeRefresh.isRefreshing = false
                                CommonMethods.showToastMessage(
                                    requireContext(),
                                    getString(R.string.timeOutMsg)
                                )
                                Log.d("failure ", t.message.toString())
                            }

                            override fun onResponse(
                                call: Call<PojoPostCommentResponse>,
                                response: Response<PojoPostCommentResponse>
                            ) {
                                if (swipeRefresh != null) {
                                    swipeRefresh.isRefreshing = false
                                    Log.d("code", response.code().toString())
                                    if (response.body() != null && response.isSuccessful) {
                                        commentsList.clear()
                                        val intent = Intent(Constants.INTENT_FILTER_MY_ORDERS)
                                        intent.putExtra("commentCount", "updated")
                                        LocalBroadcastManager.getInstance(requireContext())
                                            .sendBroadcast(intent)
                                        getComments()

                                        etComment.text = null
                                    } else {
                                        CommonMethods.dismissProgressDialog()
                                        CommonMethods.showErrorMessage(
                                            context!!,
                                            response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                        )
                                    }
                                }
                            }
                        })
                }
            }


        }


//         for scrolling to bottom when keyboard appears
//        recyclerView.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
//            Log.d("bottom", bottom.toString())
//            Log.d("oldBottom", oldBottom.toString())
//            if (bottom < oldBottom) {
//                Log.d("bottom1", bottom.toString())
//                Log.d("oldBottom1", oldBottom.toString())
////                recyclerView.smoothScrollToPosition(commentsList.size-1)
//
////                recyclerView.postDelayed(Runnable {
////                    recyclerView.smoothScrollToPosition(
////                        recyclerView.adapter!!.itemCount - 1
////                    )
////                }, 100)
//            }
//        }

    }

    override fun onResume() {
        super.onResume()
        if (!isApiHit) {
            getComments()
            isApiHit = false
        }
    }

    fun getComments() {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            swipeRefresh.isRefreshing = true
            commentsList.clear()
            RestClient.get().getComments(requireArguments().getInt(Constants.ORDER_ID))
                .enqueue(object : Callback<List<PojoGetCommentsResponseItem>> {
                    override fun onFailure(
                        call: Call<List<PojoGetCommentsResponseItem>>,
                        t: Throwable
                    ) {
                        swipeRefresh.isRefreshing = false
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<List<PojoGetCommentsResponseItem>>,
                        response: Response<List<PojoGetCommentsResponseItem>>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false
                            if (response.body() != null && response.isSuccessful) {
                                Log.e("Success", Gson().toJson(response.body()))
                                commentsList.addAll(response.body()!!)
                                Log.d("itemsTemplate", "${commentsList}")
                                adapter = CommentsRecyclerAdapter(requireContext(), commentsList)
                                recyclerView.adapter =
                                    CommentsRecyclerAdapter(requireContext(), commentsList)
//                                recyclerView.scrollToPosition(commentsList.size - 1)
//                            recyclerView.smoothScrollToPosition(commentsList.size - 1)
                                commentsDivider.visibility = View.VISIBLE
                                llEnterComments.visibility = View.VISIBLE
                                commentDone = false
                                val intentOrderDetailComment =
                                    Intent(Constants.INTENT_FILTER_ORDER_DETAIL_COMMENT_COUNT)
                                intentOrderDetailComment.putExtra(
                                    Constants.COMMENT_COUNT,
                                    commentsList.size
                                )
                                LocalBroadcastManager.getInstance(requireContext())
                                    .sendBroadcast(intentOrderDetailComment)
                            } else {
                                CommonMethods.showErrorMessage(
                                    context!!,
                                    response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                )
                            }
                        }
                    }
                })
        }
    }


}