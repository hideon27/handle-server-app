package com.example.myapplicationjava.Tools;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplicationjava.Admin.AdminQueryUsersView;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.Tools.UserInfo;
import java.util.List;

public class AdminMyAdapterQueryUser extends RecyclerView.Adapter<AdminMyAdapterQueryUser.ViewHolder> {
    private final List<UserInfo> mData;
    private Context context;

    //构造方法
    public AdminMyAdapterQueryUser(List<UserInfo> data) {
        mData = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();  //初始化
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.admin_queryusers_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        holder.account.setText(mData.get(position).getAccount());

        holder.num.setText(mData.get(position).getNum());

        holder.name.setText(String.valueOf(mData.get(position).getName()));

        holder.tel.setText(String.valueOf(mData.get(position).getTel()));

        holder.itemView.setOnClickListener( v -> {
            Intent intent = new Intent(context, AdminQueryUsersView.class);
            intent.putExtra("account", mData.get(position).getAccount());
//            Log.e("1",mData.get(position).getAccount());
            context.startActivity(intent);

            if (context != null) {
                // 使用Handler延迟执行finish
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    ((Activity) context).finish();
                }, 3000); // 3000毫秒后执行，即3秒
            }
        }); //启动新页面
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView account, name, num, tel;

        public ViewHolder(View view) {
            super(view);
            account = view.findViewById(R.id.accountContent);
            num = view.findViewById(R.id.numContent);
            name = view.findViewById(R.id.nameContent);
            tel = view.findViewById(R.id.telContent);
        }

    }
}
