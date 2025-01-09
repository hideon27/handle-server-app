package com.example.myapplicationjava.Tools.Function;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class AlertDialogFuzzyArrayAdapter<T> extends ArrayAdapter<T> {

    private List<T> originalItems; // 原始数据列表
    private List<T> filteredItems; // 过滤后的数据列表

    public AlertDialogFuzzyArrayAdapter(Context context, int resource, T[] items) {
        super(context, resource, new ArrayList<>(Arrays.asList(items)));
        this.originalItems = new ArrayList<>(Arrays.asList(items));
        this.filteredItems = new ArrayList<>(originalItems);
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                if (constraint == null || constraint.length() == 0) {
                    // 没有约束条件时，返回原始数据
                    results.values = originalItems;
                    results.count = originalItems.size();
                } else {
                    String filterString = constraint.toString().toLowerCase();
                    List<T> filteredList = new ArrayList<>();

                    for (T item : originalItems) {
                        if (item.toString().toLowerCase().contains(filterString)) {
                            filteredList.add(item);
                        }
                    }
                    results.values = filteredList;
                    results.count = filteredList.size();
                }
                return results;
            }
            @SuppressWarnings("unchecked")
            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                // 确保 filteredItems 是一个新的列表，而不是共享引用
                filteredItems.clear();
                filteredItems.addAll((List<T>) results.values);

                // 清除适配器中的旧数据并添加新数据
                clear(); // 清除适配器中的所有元素
                addAll(filteredItems); // 添加过滤后的元素
                notifyDataSetChanged(); // 通知适配器数据已更改
            }
        };
    }
}