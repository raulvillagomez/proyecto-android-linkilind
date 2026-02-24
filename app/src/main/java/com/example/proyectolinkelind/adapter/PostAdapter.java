package com.example.proyectolinkelind.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.bumptech.glide.Glide;
import androidx.recyclerview.widget.RecyclerView;
import com.example.proyectolinkelind.R;
import com.example.proyectolinkelind.model.Post;
import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    private List<Post> postList;

    public PostAdapter(List<Post> postList) {
        this.postList = postList;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        Post post = postList.get(position);

        holder.tvName.setText(post.getPublisherName());
        holder.tvHeadline.setText(post.getPublisherHeadline());
        holder.tvContent.setText(post.getPostDescription());

        String nombreParaUrl = post.getPublisherName().replace(" ", "+");


        Glide.with(holder.itemView.getContext())
                .load("https://ui-avatars.com/api/?name=" + nombreParaUrl + "&background=random&size=200&color=fff")
                .circleCrop()
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.ivProfile);

        if (post.getPostImageUrl() != null && !post.getPostImageUrl().isEmpty()) {
            holder.ivPostImage.setVisibility(View.VISIBLE);
            Glide.with(holder.itemView.getContext())
                    .load(post.getPostImageUrl())
                    .into(holder.ivPostImage);
        } else {
            holder.ivPostImage.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {

        return postList.size();
    }

    public static class PostViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvHeadline, tvContent;
        ImageView ivProfile, ivPostImage;

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvHeadline = itemView.findViewById(R.id.tvHeadline);
            tvContent = itemView.findViewById(R.id.tvContent);
            ivProfile = itemView.findViewById(R.id.ivProfile);
            ivPostImage = itemView.findViewById(R.id.ivPostImage);
        }
    }
}