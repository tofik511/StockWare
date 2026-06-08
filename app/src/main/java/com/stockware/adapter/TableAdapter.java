package com.stockware.adapter;


import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.cleveroad.adaptivetablelayout.LinkedAdaptiveTableAdapter;
import com.cleveroad.adaptivetablelayout.ViewHolderImpl;
import com.stockware.R;
import com.stockware.utils.CommonMethods;
import com.stockware.webservices.Field;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TableAdapter extends LinkedAdaptiveTableAdapter<ViewHolderImpl> {

    private final LayoutInflater mLayoutInflater;
    private final ArrayList<Field> headersArrayList;
    private final List<HashMap<String, String>> tableData;
    private final int mColumnWidth;
    private final int mRowHeight;
    private final int mHeaderHeight;
    private final int mHeaderWidth;

    public TableAdapter(Context context, ArrayList<Field> headers, List<HashMap<String, String>> allRowsData) {
        mLayoutInflater = LayoutInflater.from(context);
        headersArrayList = headers;
        tableData = allRowsData;

        mColumnWidth = CommonMethods.Companion.dpToPx(120, context);
        mRowHeight = CommonMethods.Companion.dpToPx(48, context);
        mHeaderHeight = CommonMethods.Companion.dpToPx(48, context);
        mHeaderWidth = CommonMethods.Companion.dpToPx(120, context);
    }

    @Override
    public int getRowCount() {
        if (tableData != null)
            return tableData.size();
        else
            return 1;
    }

    @Override
    public int getColumnCount() {
        return headersArrayList.size();
    }


    @NonNull
    @Override
    public ViewHolderImpl onCreateItemViewHolder(@NonNull ViewGroup parent) {
        return new TestViewHolder(mLayoutInflater.inflate(R.layout.table_view_cell_layout, parent, false));
    }

    @NonNull
    @Override
    public ViewHolderImpl onCreateColumnHeaderViewHolder(@NonNull ViewGroup parent) {
        return new TestHeaderColumnViewHolder(mLayoutInflater.inflate(R.layout.table_view_column_header_layout, parent, false));
    }

    @NonNull
    @Override
    public ViewHolderImpl onCreateRowHeaderViewHolder(@NonNull ViewGroup parent) {
        return new TestHeaderRowViewHolder(mLayoutInflater.inflate(R.layout.table_view_row_header_layout, parent, false));
    }

    @NonNull
    @Override
    public ViewHolderImpl onCreateLeftTopHeaderViewHolder(@NonNull ViewGroup parent) {
        return new TestHeaderLeftTopViewHolder(mLayoutInflater.inflate(R.layout.table_view_corner_layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderImpl viewHolder, int row, int column) {
        final TestViewHolder vh = (TestViewHolder) viewHolder;
        vh.etData.setText(tableData.get(row).get(headersArrayList.get(column - 1).getField_id()));


    }

    @Override
    public void onBindHeaderColumnViewHolder(@NonNull ViewHolderImpl viewHolder, int column) {
        TestHeaderColumnViewHolder vh = (TestHeaderColumnViewHolder) viewHolder;
        vh.tvText.setText(headersArrayList.get(column - 1).getField_name_to_display()); // skip left top header

//        vh.vLine.setBackgroundColor(color);
    }

    @Override
    public void onBindHeaderRowViewHolder(@NonNull ViewHolderImpl viewHolder, int row) {
        TestHeaderRowViewHolder vh = (TestHeaderRowViewHolder) viewHolder;
        vh.tvText.setText(tableData.get(row).get("product"));
    }

    @Override
    public void onBindLeftTopHeaderViewHolder(@NonNull ViewHolderImpl viewHolder) {
//        TestHeaderLeftTopViewHolder vh = (TestHeaderLeftTopViewHolder) viewHolder;
    }

    @Override
    public int getColumnWidth(int column) {
        return mColumnWidth;
    }

    @Override
    public int getHeaderColumnHeight() {
        return mHeaderHeight;
    }

    @Override
    public int getRowHeight(int row) {
        return mRowHeight;
    }

    @Override
    public int getHeaderRowWidth() {
        return mHeaderWidth;
    }


    //------------------------------------- view holders ------------------------------------------

    private static class TestViewHolder extends ViewHolderImpl {
        EditText etData;

        private TestViewHolder(@NonNull View itemView) {
            super(itemView);
            etData = itemView.findViewById(R.id.cell_data);

            etData.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start,
                                              int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start,
                                          int before, int count) {

                }

                @Override
                public void afterTextChanged(Editable s) {

                }
            });
        }

    }

    private static class TestHeaderColumnViewHolder extends ViewHolderImpl {
        TextView tvText;

        private TestHeaderColumnViewHolder(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.column_header_textView);
        }
    }

    private static class TestHeaderRowViewHolder extends ViewHolderImpl {
        TextView tvText;

        TestHeaderRowViewHolder(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.row_header_textView);
        }
    }

    private static class TestHeaderLeftTopViewHolder extends ViewHolderImpl {

        private TestHeaderLeftTopViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }


}
