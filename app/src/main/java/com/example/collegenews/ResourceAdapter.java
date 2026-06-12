package com.example.collegenews;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.ResourceViewHolder> {

    private List<Resource> resourceList;
    private DatabaseHelper dbHelper;
    private OnResourceRatedListener ratedListener;

    public interface OnResourceRatedListener {
        void onResourceRated();
    }

    public ResourceAdapter(List<Resource> resourceList, DatabaseHelper dbHelper, OnResourceRatedListener ratedListener) {
        this.resourceList = resourceList;
        this.dbHelper = dbHelper;
        this.ratedListener = ratedListener;
    }

    @NonNull
    @Override
    public ResourceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resource, parent, false);
        return new ResourceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResourceViewHolder holder, int position) {
        Resource resource = resourceList.get(position);
        holder.tvTitle.setText("Title Name: " + resource.getTitle());
        holder.tvCategory.setText("Resource Type: " + resource.getResourceType());
        holder.tvUrl.setText("Link URL: " + resource.getUrl());
        holder.tvDescription.setText("Description: " + resource.getDescription());
        
        // Update both the small stars and the text label
        holder.rbAvgRating.setRating(resource.getAverageRating());
        holder.tvRateLabel.setText("Rate:\n" + resource.getAverageRating() + "/5");
        
        // IMPORTANT: Set the large stars to the current rating so it makes sense to the user
        holder.rbUserRate.setRating(resource.getAverageRating());
        
        holder.btnSubmit.setOnClickListener(v -> {
            String comment = holder.etComment.getText().toString();
            if (!comment.isEmpty()) {
                Toast.makeText(v.getContext(), "Comment submitted for " + resource.getTitle(), Toast.LENGTH_SHORT).show();
                holder.etComment.setText("");
            }
        });

        holder.btnRate.setOnClickListener(v -> {
            float rating = holder.rbUserRate.getRating();
            
            // Update the resource object and the UI
            resource.setAverageRating(rating);
            holder.rbAvgRating.setRating(rating);
            holder.tvRateLabel.setText("Rate:\n" + rating + "/5");
            
            dbHelper.updateResourceRating(resource.getId(), rating);
            Toast.makeText(v.getContext(), "Rated " + rating + " stars for " + resource.getTitle(), Toast.LENGTH_SHORT).show();
            
            // Trigger the re-sort in MainActivity
            if (ratedListener != null) {
                ratedListener.onResourceRated();
            }
        });
    }

    @Override
    public int getItemCount() {
        return resourceList.size();
    }

    static class ResourceViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvUrl, tvDescription, tvRateLabel;
        RatingBar rbAvgRating, rbUserRate;
        EditText etComment;
        Button btnSubmit, btnRate;

        public ResourceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvUrl = itemView.findViewById(R.id.tv_url);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvRateLabel = itemView.findViewById(R.id.tv_rate_label);
            rbAvgRating = itemView.findViewById(R.id.rb_avg_rating);
            rbUserRate = itemView.findViewById(R.id.rb_user_rate);
            etComment = itemView.findViewById(R.id.et_comment);
            btnSubmit = itemView.findViewById(R.id.btn_submit);
            btnRate = itemView.findViewById(R.id.btn_rate);
        }
    }
}
