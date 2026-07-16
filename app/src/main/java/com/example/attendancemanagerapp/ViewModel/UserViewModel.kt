package com.example.attendancemanagerapp.ViewModel

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.attendancemanagerapp.model.UserModel
import com.example.attendancemanagerapp.repo.UserRepo

class UserViewModel (val repo: UserRepo): ViewModel() {
    fun login(email:String, password:String,
              callback:(Boolean, String) -> Unit
    ){repo.login(email,password, callback)
    }

    fun register(email: String,password: String,
                 callback: (Boolean, String, String) -> Unit
    ){repo.register(email,password, callback)
    }

    fun forgetPassword(email: String,
                       callback: (Boolean, String) -> Unit
    ){repo.forgetPassword(email, callback)
    }

    fun changePassword(newPassword: String,
                       callback: (Boolean, String) -> Unit
    ){repo.changePassword(newPassword, callback)
    }

    private val _users = MutableLiveData<UserModel?>()
    val users : MutableLiveData<UserModel?> get() = _users

    private val _allUsers = MutableLiveData<List<UserModel?>>()
    val allUsers : MutableLiveData<List<UserModel?>>get() = _allUsers

    private val _teachers = MutableLiveData<List<UserModel?>>()
    val teachers : MutableLiveData<List<UserModel?>> get() = _teachers

    private val _pendingTeachers = MutableLiveData<List<UserModel?>>()
    val pendingTeachers : MutableLiveData<List<UserModel?>> get() = _pendingTeachers

    private val _loading = MutableLiveData<Boolean>()
    val loading : MutableLiveData<Boolean> get() = _loading

    fun getUserById(id: String
    ){
        _loading.value = true
        repo.getUserById(id){
                success,msg,data->
            if(success){
                _users.value = data
                _loading.value = false
            }else{
                _users.value = null
                _loading.value = false
            }
        }
    }

    fun getAllUser() {
        _loading.value = true
        repo.getAllUser { success, message, data ->
            if (success) {
                _loading.value = false
                _allUsers.value = data
            } else {
                _loading.value = false
                _allUsers.value = emptyList()
            }
        }
    }

    fun logout(callback: (Boolean, String) -> Unit){
        repo.logout(callback)
    }

    fun addUser(id: String,model: UserModel,
                callback: (Boolean, String) -> Unit){
        repo.addUser(id, model, callback)
    }

    fun editProfile(id: String,model: UserModel,
                    callback: (Boolean, String) -> Unit
    ){repo.editProfile(id,model,callback)
    }

    fun deleteUser(id: String,
                   callback: (Boolean, String) -> Unit
    ){repo.deleteUser(id,callback)
    }

    fun getAllTeachers() {
        repo.getAllTeachers { _, _, data ->
            _teachers.value = data
        }
    }

    fun getPendingTeachers() {
        repo.getPendingTeachers { _, _, data ->
            _pendingTeachers.value = data
        }
    }

    fun approveTeacher(id: String, callback: (Boolean, String) -> Unit) {
        repo.approveTeacher(id, callback)
    }

    fun checkAdminExists(callback: (Boolean) -> Unit) {
        repo.checkAdminExists(callback)
    }

    fun createManagedAccount(context: Context, email: String, password: String,
                             callback: (Boolean, String, String) -> Unit) {
        repo.createManagedAccount(context, email, password, callback)
    }

    fun setBanStatus(id: String, banned: Boolean, callback: (Boolean, String) -> Unit) {
        repo.setBanStatus(id, banned, callback)
    }
}