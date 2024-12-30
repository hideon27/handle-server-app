package com.example.myapplicationjava.Tools;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplicationjava.R;
import com.example.myapplicationjava.User.UserQueryCoresView;
import com.example.myapplicationjava.User.UserQueryStratumsView;

import java.util.List;

public class UserMyAdapterQueryStratum extends RecyclerView.Adapter<UserMyAdapterQueryStratum.ViewHolder> {
    private final List<StratumInfo> mData;
    private Context context;

    //构造方法
    public UserMyAdapterQueryStratum(List<StratumInfo> data) {
        mData = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();  //初始化
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.user_querystratums_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        holder.stratumId.setText(mData.get(position).getStratumId());

        holder.stratumName.setText(mData.get(position).getStratumName());

        holder.stratumPro.setText(mData.get(position).getStratumPro());

        holder.stratumIntegrity.setText(mData.get(position).getStratumIntegrity());

        holder.itemView.setOnClickListener( v -> {
            Intent intent = new Intent(context, UserQueryStratumsView.class);
            intent.putExtra("stratumId", mData.get(position).getStratumId());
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
        private final TextView stratumId, stratumName, stratumPro, stratumIntegrity;

        public ViewHolder(View view) {
            super(view);


            stratumId = view.findViewById(R.id.itemStratumIdContent);
            stratumName = view.findViewById(R.id.itemStratumNameContent);
            stratumPro = view.findViewById(R.id.itemStratumProContent);
            stratumIntegrity = view.findViewById(R.id.itemStratumIntegrityContent);
        }

    }
}
