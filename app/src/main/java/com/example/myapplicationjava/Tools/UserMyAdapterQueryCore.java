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

import java.util.List;

public class UserMyAdapterQueryCore extends RecyclerView.Adapter<UserMyAdapterQueryCore.ViewHolder> {
    private final List<ImageInfo> mData;
    private Context context;

    //构造方法
    public UserMyAdapterQueryCore(List<ImageInfo> data) {
        mData = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();  //初始化
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.user_querycores_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        holder.name.setText(mData.get(position).getPictureName());

        holder.sname.setText(mData.get(position).getSidName());

        holder.start.setText(String.valueOf(mData.get(position).getStart()));

        holder.end.setText(String.valueOf(mData.get(position).getEnd()));

        holder.itemView.setOnClickListener( v -> {
            Intent intent = new Intent(context, UserQueryCoresView.class);
            intent.putExtra("imageId", mData.get(position).getImageId());
            intent.putExtra("pictureName", mData.get(position).getPictureName());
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
        private final TextView name, sname, start, end;

        public ViewHolder(View view) {
            super(view);
            name = view.findViewById(R.id.pictureNameContent);
            sname = view.findViewById(R.id.sidNameContent);
            start = view.findViewById(R.id.startContent);
            end = view.findViewById(R.id.endContent);
        }

    }
}
