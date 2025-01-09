package com.example.myapplicationjava.Tools.Function;

import android.app.AlertDialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import androidx.annotation.LayoutRes;
import androidx.annotation.IdRes;

import com.example.myapplicationjava.Tools.Function.AlertDialogFuzzyArrayAdapter;

import java.util.concurrent.atomic.AtomicReference;


public class AlertDialogUtil {




    // 定义一个回调接口，用于返回选择的结果
    public interface OnSelectionConfirmedListener<T> {
        void onSelectionConfirmed(T selectedItem);
    }

    /**
     * 创建并显示带有搜索功能的单选选择对话框。
     *
     * @param context 应用程序上下文
     * @param items   项目列表（可以是任何类型）
     * @param layoutId 自定义布局资源ID
     * @param searchEditTextId 搜索框的资源ID
     * @param listViewId 列表视图的资源ID
     * @param listener 用户确认选择项目的监听器
     * @param <T>      项目列表中元素的类型
     */
    public static <T> AlertDialog showGenericSearchableSelectionDialog(
            Context context,
            T[] items,
            @LayoutRes int layoutId,
            @IdRes int searchEditTextId,
            @IdRes int listViewId,
            final OnSelectionConfirmedListener<T> listener) {



        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(layoutId, null);

        final EditText searchEditText = view.findViewById(searchEditTextId);
        final ListView listView = view.findViewById(listViewId);


        // 准备数据源和适配器
        ArrayAdapter<T> adapter = new AlertDialogFuzzyArrayAdapter<>(context, android.R.layout.simple_list_item_single_choice, items);
        listView.setAdapter(adapter);
        listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        // 设置文本变化监听器
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 根据输入过滤列表
                adapter.getFilter().filter(s);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 设置选项点击事件
        final T[] finalItems = items; // 确保在匿名内部类中使用时items不会被GC回收
        // 使用 AtomicReference 来保存当前选中的项目对象
        final AtomicReference<T> selectedItemHolder = new AtomicReference<>(null);

        listView.setOnItemClickListener((parent, view1, position, id) -> {

//            listView.setItemChecked(position, true);

            selectedItemHolder.set(adapter.getItem(position));
            listView.setItemChecked(position, true);
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        final AlertDialog dialog = builder.setView(view)
                .setPositiveButton("确定", (dialog1, which) -> {

                    T selectedItem = selectedItemHolder.get();
                    if (selectedItem != null && listener != null) {
                        listener.onSelectionConfirmed(selectedItem);
                    }

//                    int position = listView.getCheckedItemPosition();
//                    if (position >= 0 && position < finalItems.length && listener != null) {
//                        listener.onSelectionConfirmed(finalItems[position]);
//                    }

                    dialog1.dismiss(); // 关闭对话框
                })
                .setNegativeButton("取消", (dialog1, which) -> dialog1.dismiss())
                .create();

        dialog.show();

        return dialog;
    }
}