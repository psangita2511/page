package com.example.mvvmapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mvvmapp.model.Post
import com.example.mvvmapp.model.Resource
import com.example.mvvmapp.repository.PostRepository
import kotlinx.coroutines.launch

class PostViewModel : ViewModel() {

    private val repository = PostRepository()

    // Pagination state
    private var currentPage = 0
    private val pageSize = 10
    private var isLastPage = false
    var isLoading = false

    // All posts accumulated
    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> get() = _posts

    // Loading state for first page
    private val _loadingState = MutableLiveData<Resource<Boolean>>()
    val loadingState: LiveData<Resource<Boolean>> get() = _loadingState

    // Append loader (bottom of list)
    private val _appendLoading = MutableLiveData<Boolean>()
    val appendLoading: LiveData<Boolean> get() = _appendLoading

    // Error message
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    private val postList = mutableListOf<Post>()

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        currentPage = 0
        isLastPage = false
        postList.clear()
        _posts.value = emptyList()
        fetchPosts(isFirstPage = true)
    }

    fun loadNextPage() {
        if (!isLoading && !isLastPage) {
            fetchPosts(isFirstPage = false)
        }
    }

    private fun fetchPosts(isFirstPage: Boolean) {
        if (isFirstPage) {
            _loadingState.value = Resource.Loading()
        } else {
            _appendLoading.value = true
        }
        isLoading = true

        viewModelScope.launch {
            val result = repository.getPosts(page = currentPage, pageSize = pageSize)

            when (result) {
                is Resource.Success -> {
                    val newPosts = result.data
                    isLastPage = newPosts.size < pageSize
                    currentPage++
                    postList.addAll(newPosts)
                    _posts.value = postList.toList()

                    if (isFirstPage) {
                        _loadingState.value = Resource.Success(true)
                    } else {
                        _appendLoading.value = false
                    }
                    _errorMessage.value = null
                }

                is Resource.Error -> {
                    if (isFirstPage) {
                        _loadingState.value = Resource.Error(result.message)
                    } else {
                        _appendLoading.value = false
                    }
                    _errorMessage.value = result.message
                }

                is Resource.Loading -> { /* handled above */ }
            }
            isLoading = false
        }
    }
}
