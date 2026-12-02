package com.kendrick.dicodingevent.ui.search

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.kendrick.dicodingevent.R
import com.kendrick.dicodingevent.data.UiState
import com.kendrick.dicodingevent.databinding.ActivitySearchBinding
import com.kendrick.dicodingevent.ui.ViewModelFactory
import com.kendrick.dicodingevent.ui.common.EventAdapter
import com.kendrick.dicodingevent.ui.detail.DetailActivity

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private val viewModel: SearchViewModel by viewModels { ViewModelFactory.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = EventAdapter { DetailActivity.start(this, it.id) }
        binding.rvEvents.layoutManager = LinearLayoutManager(this)
        binding.rvEvents.adapter = adapter

        binding.btnBack.setOnClickListener { finish() }
        binding.tvMessage.setOnClickListener { viewModel.retry() }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                val keyword = query?.trim().orEmpty()
                if (keyword.isNotEmpty()) viewModel.search(keyword)
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?) = false
        })

        viewModel.result.observe(this) { state ->
            binding.progressBar.isVisible = state is UiState.Loading
            when (state) {
                is UiState.Loading -> {
                    binding.tvMessage.isVisible = false
                    binding.rvEvents.isVisible = false
                }
                is UiState.Error -> {
                    binding.rvEvents.isVisible = false
                    binding.tvMessage.isVisible = true
                    binding.tvMessage.text = getString(R.string.error_retry, state.message)
                }
                is UiState.Success -> {
                    val empty = state.data.isEmpty()
                    binding.tvMessage.isVisible = empty
                    binding.tvMessage.setText(R.string.search_empty)
                    binding.rvEvents.isVisible = !empty
                    adapter.submitList(state.data)
                }
            }
        }
    }
}
