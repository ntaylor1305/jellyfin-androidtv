package org.jellyfin.androidtv.ui.browsing

import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.TextViewCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.jellyfin.androidtv.R
import org.jellyfin.androidtv.util.PlaybackHelper
import org.jellyfin.sdk.api.client.ApiClient
import org.jellyfin.sdk.api.client.extensions.libraryApi
import org.jellyfin.sdk.model.api.BaseItemDto
import org.jellyfin.sdk.model.api.BaseItemKind
import org.jellyfin.sdk.model.api.CollectionType
import org.koin.android.ext.android.get
import timber.log.Timber

/**
 * Music videos fork: labelled Play all / Shuffle buttons under the title of a browse grid,
 * shown only for the Music Videos library and the folders inside it.
 */
fun Fragment.addMusicVideoButtons(container: LinearLayout, folder: BaseItemDto) {
	val api = get<ApiClient>()
	val playbackHelper = get<PlaybackHelper>()

	viewLifecycleOwner.lifecycleScope.launch {
		val show = runCatching { isInMusicVideosLibrary(api, folder) }
			.onFailure { Timber.w(it, "Could not tell whether %s is in a Music Videos library", folder.id) }
			.getOrDefault(false)
		if (!show || view == null) return@launch

		container.addView(musicVideoButton(R.drawable.ic_play, R.string.lbl_play_all) {
			playbackHelper.retrieveAndPlay(folder.id, false, requireContext())
		})
		container.addView(musicVideoButton(R.drawable.ic_shuffle, R.string.lbl_shuffle_all) {
			playbackHelper.retrieveAndPlay(folder.id, true, requireContext())
		})
		container.isVisible = true
	}
}

private suspend fun isInMusicVideosLibrary(api: ApiClient, folder: BaseItemDto): Boolean {
	if (folder.collectionType == CollectionType.MUSICVIDEOS) return true
	if (folder.type != BaseItemKind.FOLDER) return false

	val ancestors by api.libraryApi.getAncestors(folder.id)
	return ancestors.any { it.collectionType == CollectionType.MUSICVIDEOS }
}

private fun Fragment.musicVideoButton(@DrawableRes icon: Int, @StringRes label: Int, onClick: () -> Unit): Button {
	val context = requireContext()
	return Button(context, null, 0, R.style.Button_Default).apply {
		text = getString(label)
		isAllCaps = false
		setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0)
		TextViewCompat.setCompoundDrawableTintList(this, ContextCompat.getColorStateList(context, R.drawable.button_icon_tint))
		isFocusable = true
		setOnClickListener { onClick() }
		layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
			marginEnd = (12 * resources.displayMetrics.density).toInt()
		}
	}
}
