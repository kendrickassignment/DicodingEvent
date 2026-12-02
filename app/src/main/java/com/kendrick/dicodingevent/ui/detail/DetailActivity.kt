package com.kendrick.dicodingevent.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.text.HtmlCompat
import com.bumptech.glide.Glide
import com.kendrick.dicodingevent.R
import com.kendrick.dicodingevent.data.response.DetailEvent
import com.kendrick.dicodingevent.databinding.ActivityDetailBinding
import com.kendrick.dicodingevent.ui.ViewModelFactory
import com.kendrick.dicodingevent.ui.common.bind
import com.kendrick.dicodingevent.util.formatEventTime

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels { ViewModelFactory.getInstance(this) }
    private var currentEvent: DetailEvent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val id = intent.getIntExtra(EXTRA_ID, -1)
        if (id == -1) {
            finish()
            return
        }

        binding.btnRegister.isEnabled = false
        binding.tvError.setOnClickListener { viewModel.load(id, force = true) }
        binding.fabFavorite.setOnClickListener {
            currentEvent?.let { viewModel.toggleFavorite(it) }
        }

        viewModel.event.observe(this) { state ->
            state.bind(binding.progressBar, binding.tvError, binding.scrollView) { showEvent(it) }
        }
        viewModel.isFavorite.observe(this) { showFavorite(it) }
        viewModel.load(id)
    }

    private fun showEvent(event: DetailEvent) {
        currentEvent = event
        Glide.with(this)
            .load(event.mediaCover.ifBlank { event.imageLogo })
            .into(binding.ivCover)

        val remaining = (event.quota - event.registrants).coerceAtLeast(0)
        binding.tvName.text = event.name
        binding.tvOwner.text = getString(R.string.detail_owner, event.ownerName)
        binding.tvTime.text = getString(R.string.detail_time, formatEventTime(event.beginTime))
        binding.tvQuota.text = getString(R.string.detail_quota, remaining)
        binding.tvDescription.text =
            HtmlCompat.fromHtml(event.description, HtmlCompat.FROM_HTML_MODE_LEGACY)
        binding.tvDescription.movementMethod = LinkMovementMethod.getInstance()

        binding.btnRegister.isEnabled = event.link.isNotBlank()
        binding.btnRegister.setOnClickListener { openLink(event.link) }
    }

    private fun showFavorite(isFavorite: Boolean) {
        binding.fabFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
        )
        binding.fabFavorite.contentDescription = getString(
            if (isFavorite) R.string.remove_favorite else R.string.add_favorite
        )
    }

    private fun openLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val EXTRA_ID = "extra_id"

        fun newIntent(context: Context, id: Int): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_ID, id)

        fun start(context: Context, id: Int) {
            context.startActivity(newIntent(context, id))
        }
    }
}
