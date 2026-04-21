package com.example.mvvmapp.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mvvmapp.databinding.ActivityMainBinding
import com.example.mvvmapp.model.Resource
import com.example.mvvmapp.utils.PaginationScrollListener
import com.example.mvvmapp.viewmodel.PostViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: PostViewModel by viewModels()
    private lateinit var postAdapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeViewModel()
        setupSwipeRefresh()
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter()
        val layoutManager = LinearLayoutManager(this)

        binding.recyclerView.apply {
            adapter = postAdapter
            this.layoutManager = layoutManager
            setHasFixedSize(false)
        }

        // Attach pagination scroll listener
        binding.recyclerView.addOnScrollListener(object : PaginationScrollListener(layoutManager) {
            override fun loadMoreItems() {
                viewModel.loadNextPage()
            }

            override fun isLastPage(): Boolean = viewModel.isLoading

            override fun isLoading(): Boolean = viewModel.isLoading
        })
    }

    private fun observeViewModel() {
        // Observe first-page loading state
        viewModel.loadingState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.recyclerView.visibility = View.GONE
                    binding.tvError.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.recyclerView.visibility = View.VISIBLE
                    binding.tvError.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    if (postAdapter.itemCount == 0) {
                        binding.errorContainer.visibility = View.VISIBLE
                        binding.tvError.text = state.message
                    } else {
                        binding.recyclerView.visibility = View.VISIBLE
                    }
                }
            }
        }

        // Observe post list
        viewModel.posts.observe(this) { posts ->
            postAdapter.submitList(posts)
        }

        // Observe append (bottom) loading
        viewModel.appendLoading.observe(this) { isLoading ->
            if (isLoading) postAdapter.showLoading()
            else postAdapter.hideLoading()
        }

        // Observe errors (for append pages)
        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadFirstPage()
        }
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light
        )
    }
}
