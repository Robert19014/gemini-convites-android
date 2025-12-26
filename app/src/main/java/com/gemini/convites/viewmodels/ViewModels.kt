package com.gemini.convites.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemini.convites.data.Repository
import com.gemini.convites.models.Invite
import com.gemini.convites.models.InviteStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: Repository? = null) : ViewModel() {
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    private val _currentUser = MutableStateFlow<String?>(null)
    val currentUser: StateFlow<String?> = _currentUser

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val result = repository?.login(email, password)
                if (result?.isSuccess == true) {
                    _isAuthenticated.value = true
                    _currentUser.value = email
                } else {
                    _error.value = "Falha ao fazer login"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Erro desconhecido"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository?.logout()
            _isAuthenticated.value = false
            _currentUser.value = null
        }
    }
}

class InvitesViewModel(private val repository: Repository? = null) : ViewModel() {
    private val _stats = MutableStateFlow<InviteStats?>(null)
    val stats: StateFlow<InviteStats?> = _stats

    private val _invites = MutableStateFlow<List<Invite>>(emptyList())
    val invites: StateFlow<List<Invite>> = _invites

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadStats() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository?.getStats()
                if (result?.isSuccess == true) {
                    _stats.value = result.getOrNull()
                } else {
                    _error.value = "Falha ao carregar estatísticas"
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadInvites(page: Int = 1, status: String? = null, search: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository?.getInvites(page, status, search)
                if (result?.isSuccess == true) {
                    _invites.value = result.getOrNull()?.invites ?: emptyList()
                } else {
                    _error.value = "Falha ao carregar convites"
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteInvite(id: Int) {
        viewModelScope.launch {
            try {
                val result = repository?.deleteInvite(id)
                if (result?.isSuccess == true) {
                    loadInvites()
                    loadStats()
                } else {
                    _error.value = "Falha ao deletar convite"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun renewInvite(id: Int) {
        viewModelScope.launch {
            try {
                val result = repository?.renewInvite(id)
                if (result?.isSuccess == true) {
                    loadInvites()
                    loadStats()
                } else {
                    _error.value = "Falha ao renovar convite"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun createInvite(
        sellerEmailId: Int,
        sellerEmail: String,
        clientName: String,
        clientEmail: String,
        sentDate: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository?.createInvite(
                    sellerEmailId,
                    sellerEmail,
                    clientName,
                    clientEmail,
                    sentDate
                )
                if (result?.isSuccess == true) {
                    loadInvites()
                    loadStats()
                } else {
                    _error.value = "Falha ao criar convite"
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateInvite(
        id: Int,
        clientName: String? = null,
        clientEmail: String? = null,
        status: String? = null
    ) {
        viewModelScope.launch {
            try {
                val result = repository?.updateInvite(id, clientName, clientEmail, status)
                if (result?.isSuccess == true) {
                    loadInvites()
                    loadStats()
                } else {
                    _error.value = "Falha ao atualizar convite"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
