package es.udc.psi.saywhat.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.udc.psi.saywhat.databinding.ItemLeaderboardBinding;
import es.udc.psi.saywhat.user.User;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    private final List<User> users;
    private static boolean showScores = true;

    public LeaderboardAdapter(List<User> users) {
        this(users, true);
    }

    public LeaderboardAdapter(List<User> users, boolean showScores) {
        this.users = users;
        this.showScores = showScores;
    } // constructor for multiplayer

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate using the generated Binding class
        ItemLeaderboardBinding binding = ItemLeaderboardBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        holder.bind(user, position);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        // Hold a reference to the binding
        private final ItemLeaderboardBinding binding;

        public ViewHolder(ItemLeaderboardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(User user, int position) {
            // Access views directly through the binding object
            binding.tvRank.setText(String.valueOf(position + 1));
            binding.tvName.setText(user.getName());
            binding.tvScoreVal.setText(String.valueOf(user.getHighScore()));

            if (showScores) {
                // Singleplayer - show the score
                binding.tvScoreVal.setVisibility(View.VISIBLE);
                binding.tvScoreVal.setText(String.valueOf(user.getHighScore()));
            } else {
                // Multiplayer - hide the score
                binding.tvScoreVal.setVisibility(View.GONE);
            }
        }
    }
}