package com.example.mvvmapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.mvvmapp.R
import com.example.mvvmapp.model.Post

class PostAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_POST = 0
        private const val VIEW_TYPE_LOADING = 1
    }

    private val items = mutableListOf<Post>()
    private var isLoadingAdded = false

    // ─── ViewHolders ─────────────────────────────────────────────────────────

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvBody: TextView = itemView.findViewById(R.id.tvBody)
        val tvPostId: TextView = itemView.findViewById(R.id.tvPostId)
        val tvUserId: TextView = itemView.findViewById(R.id.tvUserId)

        fun bind(post: Post) {
            tvPostId.text = "#${post.id}"
            tvUserId.text = "User ${post.userId}"
            tvTitle.text = post.title.replaceFirstChar { it.uppercase() }
            tvBody.text = post.body
        }
    }

    inner class LoadingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    // ─── Adapter overrides ───────────────────────────────────────────────────

    override fun getItemViewType(position: Int): Int {
        return if (isLoadingAdded && position == items.size) VIEW_TYPE_LOADING
        else VIEW_TYPE_POST
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_POST) {
            val view = inflater.inflate(R.layout.item_post, parent, false)
            PostViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_loading, parent, false)
            LoadingViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is PostViewHolder) {
            holder.bind(items[position])
        }
    }

    override fun getItemCount(): Int = items.size + if (isLoadingAdded) 1 else 0

    // ─── Public helpers ──────────────────────────────────────────────────────

    fun submitList(newList: List<Post>) {
        val diffResult = DiffUtil.calculateDiff(PostDiffCallback(items, newList))
        items.clear()
        items.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    fun showLoading() {
        if (!isLoadingAdded) {
            isLoadingAdded = true
            notifyItemInserted(items.size)
        }
    }

    fun hideLoading() {
        if (isLoadingAdded) {
            isLoadingAdded = false
            notifyItemRemoved(items.size)
        }
    }

    // ─── DiffUtil ────────────────────────────────────────────────────────────

    class PostDiffCallback(
        private val oldList: List<Post>,
        private val newList: List<Post>
    ) : DiffUtil.Callback() {
        override fun getOldListSize() = oldList.size
        override fun getNewListSize() = newList.size
        override fun areItemsTheSame(o: Int, n: Int) = oldList[o].id == newList[n].id
        override fun areContentsTheSame(o: Int, n: Int) = oldList[o] == newList[n]
    }
}
