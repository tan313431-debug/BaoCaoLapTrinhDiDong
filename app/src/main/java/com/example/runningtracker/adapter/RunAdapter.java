package com.example.runningtracker.adapter; // Đúng thư mục con của mày

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

// IMPORT ĐÚNG CÁC CLASS Ở THƯ MỤC CHA ĐỂ HẾT BÁO LỖI ĐỎ
import com.example.runningtracker.R;
import com.example.runningtracker.Run;
import com.example.runningtracker.MapDetailActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RunAdapter extends RecyclerView.Adapter<RunAdapter.RunViewHolder> {

    private Context context;
    private List<Run> runList;

    public RunAdapter(Context context, List<Run> runList) {
        this.context = context;
        this.runList = runList;
    }

    @NonNull
    @Override
    public RunViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_run, parent, false);
        return new RunViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RunViewHolder holder, int position) {
        Run currentRun = runList.get(position);

        // Định dạng hiển thị ngày tháng chạy
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.tvItemDate.setText(sdf.format(new Date(currentRun.getTimestamp())));

        // Định dạng hiển thị khoảng cách (km)
        double distanceKm = currentRun.getDistanceMeters() / 1000.0;
        holder.tvItemDistance.setText(String.format(Locale.getDefault(), "%.2f km", distanceKm));

        // Định dạng hiển thị thời gian (Phút:Giây)
        int mins = currentRun.getDurationSeconds() / 60;
        int secs = currentRun.getDurationSeconds() % 60;
        holder.tvItemDuration.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));

        // Hiển thị lượng Calo tiêu thụ
        holder.tvItemCalories.setText(currentRun.getCalories() + " kcal");

        // 🔥 QUY TRÌNH: Khi bấm vào 1 dòng lịch sử bất kỳ -> Chuyển sang MapDetailActivity và gửi kèm RUN_ID
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MapDetailActivity.class);
            intent.putExtra("RUN_ID", currentRun.getId()); // Gửi ID chính xác sang để lấy đúng dữ liệu lộ trình
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return runList != null ? runList.size() : 0;
    }

    public static class RunViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemDate, tvItemDistance, tvItemDuration, tvItemCalories;

        public RunViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemDate = itemView.findViewById(R.id.tvItemDate);
            tvItemDistance = itemView.findViewById(R.id.tvItemDistance);
            tvItemDuration = itemView.findViewById(R.id.tvItemDuration);
            tvItemCalories = itemView.findViewById(R.id.tvItemCalories);
        }
    }
}