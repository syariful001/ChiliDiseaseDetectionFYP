package com.example.chilidiseasedetectionfyp;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private ArrayList<HistoryModel> list;
    private Context context;

    public HistoryAdapter(ArrayList<HistoryModel> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        HistoryModel item = list.get(position);

        holder.tvDisease.setText(item.getDisease());
        holder.tvTime.setText(item.getTimestamp());

        try {
            Uri uri = Uri.parse(item.getImageUri());

            if (uri != null && uri.getScheme() != null) {
                holder.imageHistory.setImageURI(uri);
            } else {
                holder.imageHistory.setImageResource(android.R.drawable.ic_menu_report_image);
            }

        } catch (Exception e) {
            holder.imageHistory.setImageResource(android.R.drawable.ic_menu_report_image);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imageHistory;
        TextView tvDisease, tvTime;

        public ViewHolder(View itemView) {
            super(itemView);

            imageHistory = itemView.findViewById(R.id.historyImage);
            tvDisease = itemView.findViewById(R.id.historyDisease);
            tvTime = itemView.findViewById(R.id.historyTime);
        }
    }
}
