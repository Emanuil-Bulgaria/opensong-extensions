package bg.emanuil.presentation.lower_thirds_song

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bg.emanuil.opensong.OpenSongRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class LowerThirdsSongViewModel(
    repository: OpenSongRepository
): ViewModel() {
    val text = repository.body.map {
        it
            ?.replace("\n", " ")
            ?.replace("\r", "");
    }.stateIn(
        initialValue = null,
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
    );
}