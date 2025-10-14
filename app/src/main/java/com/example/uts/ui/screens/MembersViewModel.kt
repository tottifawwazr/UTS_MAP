package com.example.uts.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.uts.ServiceLocator
import com.example.uts.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MembersViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ServiceLocator.provideRepository(app)

    val search = MutableStateFlow("")
    val members: StateFlow<List<MemberEntity>> =
        search
            .debounce(150)
            .flatMapLatest { q ->
                if (q.isBlank()) repo.observeMembers()
                else repo.searchMembers(q)
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setQuery(q: String) {
        viewModelScope.launch { search.emit(q) }
    }
}
