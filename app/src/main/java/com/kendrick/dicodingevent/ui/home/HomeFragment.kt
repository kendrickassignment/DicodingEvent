package com.kendrick.dicodingevent.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kendrick.dicodingevent.data.EventType
import com.kendrick.dicodingevent.databinding.FragmentHomeBinding
import com.kendrick.dicodingevent.ui.ViewModelFactory
import com.kendrick.dicodingevent.ui.common.EventAdapter
import com.kendrick.dicodingevent.ui.common.bind
import com.kendrick.dicodingevent.ui.detail.DetailActivity
import com.kendrick.dicodingevent.ui.list.EventViewModel
import com.kendrick.dicodingevent.ui.search.SearchActivity

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EventViewModel by activityViewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val upcomingAdapter = EventAdapter(carousel = true) {
            DetailActivity.start(requireContext(), it.id)
        }
        val finishedAdapter = EventAdapter { DetailActivity.start(requireContext(), it.id) }

        binding.rvUpcoming.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvUpcoming.adapter = upcomingAdapter
        binding.rvFinished.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFinished.adapter = finishedAdapter

        binding.btnSearch.setOnClickListener {
            startActivity(Intent(requireContext(), SearchActivity::class.java))
        }
        binding.tvErrorUpcoming.setOnClickListener {
            viewModel.load(EventType.UPCOMING, force = true)
        }
        binding.tvErrorFinished.setOnClickListener {
            viewModel.load(EventType.FINISHED, force = true)
        }

        viewModel.events(EventType.UPCOMING).observe(viewLifecycleOwner) { state ->
            state.bind(binding.progressUpcoming, binding.tvErrorUpcoming, binding.rvUpcoming) {
                upcomingAdapter.submitList(it.take(MAX_ITEMS))
            }
        }
        viewModel.events(EventType.FINISHED).observe(viewLifecycleOwner) { state ->
            state.bind(binding.progressFinished, binding.tvErrorFinished, binding.rvFinished) {
                finishedAdapter.submitList(it.take(MAX_ITEMS))
            }
        }

        viewModel.load(EventType.UPCOMING)
        viewModel.load(EventType.FINISHED)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val MAX_ITEMS = 5
    }
}
