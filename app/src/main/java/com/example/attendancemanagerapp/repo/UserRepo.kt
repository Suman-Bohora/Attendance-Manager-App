package com.example.attendancemanagerapp.repo

import android.content.Context
import com.example.attendancemanagerapp.model.UserModel

interface UserRepo {
    fun login(email:String, password:String,
              callback:(Boolean, String) -> Unit)

    fun register(email: String,password: String,
                 callback: (Boolean, String, String) -> Unit)

    fun forgetPassword(email: String,
                       callback: (Boolean, String) -> Unit)

    fun changePassword(newPassword: String,
                       callback: (Boolean, String) -> Unit)

    fun getUserById(id: String,
                    callback: (Boolean, String, UserModel?) -> Unit)

    fun getAllUser(callback: (Boolean, String, List<UserModel?>) -> Unit)

    fun logout(callback: (Boolean, String) -> Unit)

    fun addUser(id: String,model: UserModel,
                callback: (Boolean, String) -> Unit)

    fun editProfile(id: String,model: UserModel,
                    callback: (Boolean, String) -> Unit)

    fun deleteUser(id: String,
                   callback: (Boolean, String) -> Unit)

    fun getAllTeachers(callback: (Boolean, String, List<UserModel?>) -> Unit)

    fun getPendingTeachers(callback: (Boolean, String, List<UserModel?>) -> Unit)

    fun approveTeacher(id: String, callback: (Boolean, String) -> Unit)

    fun checkAdminExists(callback: (Boolean) -> Unit)

    fun createManagedAccount(context: Context, email: String, password: String,
                             callback: (Boolean, String, String) -> Unit)

    fun setBanStatus(id: String, banned: Boolean, callback: (Boolean, String) -> Unit)
}