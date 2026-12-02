package com.kendrick.dicodingevent.ui.favorite

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kendrick.dicodingevent.R
import com.kendrick.dicodingevent.data.response.ListEventsItem
import com.kendrick.dicodingevent.databinding.FragmentEventListBinding
import com.kendrick.dicodingevent.ui.ViewModelFactory
import com.kendrick.dicodingevent.ui.common.EventAdapter
import com.kendrick.dicodingevent.ui.detail.DetailActivity

class FavoriteFragment : Fragment() {

    private var _binding: FragmentEventListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoriteViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTitle.setText(R.string.title_favorite_event)
        binding.tvSubtitle.setText(R.string.subtitle_favorite)

        val adapter = EventAdapter { DetailActivity.start(requireContext(), it.id) }
        binding.rvEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEvents.adapter = adapter

        // Room emits again after every insert/delete, so the list is always up to date.
        viewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            adapter.submitList(
                favorites.map { ListEventsItem(id = it.id, name = it.name, mediaCover = it.mediaCover) }
            )
            binding.rvEvents.isVisible = favorites.isNotEmpty()
            binding.tvError.isVisible = favorites.isEmpty()
            binding.tvError.setText(R.string.favorite_empty)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
