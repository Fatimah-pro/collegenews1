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

/**
 * ResourceAdapter: Bridges the resource data list and the RecyclerView UI.
 * Handles the display of each news item and manages user interactions like rating and commenting.
 */
public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.ResourceViewHolder> {

    private List<Resource> resourceList;
    private DatabaseHelper dbHelper;
    private OnResourceRatedListener ratedListener;

    /**
     * Interface to communicate rating events back to the Activity (e.g., for re-sorting).
     */
    public interface OnResourceRatedListener {
        void onResourceRated();
    }

    public ResourceAdapter(List<Resource> resourceList, DatabaseHelper dbHelper, OnResourceRatedListener ratedListener) {
        this.resourceList = resourceList;
        this.dbHelper = dbHelper;
        this.ratedListener = ratedListener;
    }

    /**
     * Inflates the layout for an individual resource item.
     */
    @NonNull
    @Override
    public ResourceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resource, parent, false);
        return new ResourceViewHolder(view);
    }

    /**
     * Binds data from a Resource object to the UI components in the ViewHolder.
     */
    @Override
    public void onBindViewHolder(@NonNull ResourceViewHolder holder, int position) {
        Resource resource = resourceList.get(position);
        
        // Display basic resource information
        holder.tvTitle.setText("Title Name: " + resource.getTitle());
        holder.tvCategory.setText("Resource Type: " + resource.getResourceType());
        holder.tvUrl.setText("Link URL: " + resource.getUrl());
        holder.tvDescription.setText("Description: " + resource.getDescription());
        
        // Update the average rating display (stars and text)
        holder.rbAvgRating.setRating(resource.getAverageRating());
        holder.tvRateLabel.setText("Rate:\n" + resource.getAverageRating() + "/5");
        
        // Set the interactive rating bar to reflect the current known rating
        holder.rbUserRate.setRating(resource.getAverageRating());
        
        // Handle comment submission
        holder.btnSubmit.setOnClickListener(v -> {
            String comment = holder.etComment.getText().toString();
            if (!comment.isEmpty()) {
                Toast.makeText(v.getContext(), "Comment submitted for " + resource.getTitle(), Toast.LENGTH_SHORT).show();
                holder.etComment.setText(""); // Clear input after submission
            }
        });

        // Handle rating submission
        holder.btnRate.setOnClickListener(v -> {
            float rating = holder.rbUserRate.getRating();
            
            // 1. Update the local resource object state
            resource.setAverageRating(rating);
            
            // 2. Update the UI components within the item
            holder.rbAvgRating.setRating(rating);
            holder.tvRateLabel.setText("Rate:\n" + rating + "/5");
            
            // 3. Persist the change to the database
            dbHelper.updateResourceRating(resource.getId(), rating);
            Toast.makeText(v.getContext(), "Rated " + rating + " stars for " + resource.getTitle(), Toast.LENGTH_SHORT).show();
            
            // 4. Notify the listener (MainActivity) to trigger a list re-sort
            if (ratedListener != null) {
                ratedListener.onResourceRated();
            }
        });
    }

    /**
     * Returns the total number of items in the list.
     */
    @Override
    public int getItemCount() {
        return resourceList.size();
    }

    /**
     * ViewHolder: Inner class that holds references to all UI components in an item layout.
     */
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
