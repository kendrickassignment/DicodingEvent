package com.kendrick.dicodingevent.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kendrick.dicodingevent.R
import com.kendrick.dicodingevent.data.EventType
import com.kendrick.dicodingevent.databinding.FragmentEventListBinding
import com.kendrick.dicodingevent.ui.ViewModelFactory
import com.kendrick.dicodingevent.ui.common.EventAdapter
import com.kendrick.dicodingevent.ui.common.bind
import com.kendrick.dicodingevent.ui.detail.DetailActivity

/** Used for both "Upcoming" (active = 1) and "Finished" (active = 0), see nav_graph.xml. */
class EventListFragment : Fragment() {

    private var _binding: FragmentEventListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EventViewModel by activityViewModels {
        ViewModelFactory.getInstance(requireContext())
    }
    private val active: Int by lazy { requireArguments().getInt(ARG_ACTIVE) }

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

        binding.tvSubtitle.setText(
            if (active == EventType.UPCOMING) R.string.subtitle_upcoming
            else R.string.subtitle_finished
        )

        val adapter = EventAdapter { DetailActivity.start(requireContext(), it.id) }
        binding.rvEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEvents.adapter = adapter

        binding.tvError.setOnClickListener { viewModel.load(active, force = true) }

        viewModel.events(active).observe(viewLifecycleOwner) { state ->
            state.bind(binding.progressBar, binding.tvError, binding.rvEvents) {
                adapter.submitList(it)
            }
        }
        viewModel.load(active)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val ARG_ACTIVE = "active"
    }
}
