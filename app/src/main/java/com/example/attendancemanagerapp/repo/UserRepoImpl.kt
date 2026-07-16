package com.example.attendancemanagerapp.repo

import android.content.Context
import com.example.attendancemanagerapp.model.UserModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class UserRepoImpl : UserRepo {
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance()
    val ref = database.getReference("users")

    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email,password)
            .addOnCompleteListener {
                if (it.isSuccessful){
                    callback(true,"${auth.currentUser?.uid}")
                } else {
                    callback(false,"${it.exception?.message}")
                }
            }
    }

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email,password)
            .addOnCompleteListener {
                if (it.isSuccessful){
                    callback(true,"Registered","${auth.currentUser?.uid}")
                } else {
                    callback(false,"${it.exception?.message}","")
                }
            }
    }

    override fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.sendPasswordResetEmail(email.trim()).addOnCompleteListener {
            if (it.isSuccessful){
                callback(true,"Reset Link sent to $email")
            } else {
                callback(false,"${it.exception?.message}")
            }
        }
    }

    override fun changePassword(newPassword: String, callback: (Boolean, String) -> Unit) {
        val user = auth.currentUser
        user?.updatePassword(newPassword)?.addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Password changed successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        } ?: callback(false, "User not logged in")
    }

    override fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    ) {
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()){
                    val user = snapshot.getValue(UserModel::class.java)
                    callback(true,"User fetched",user)
                } else {
                    callback(false,"User not found",null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false,"${error.message}",null)
            }
        })
    }

    override fun getAllUser(callback: (Boolean, String, List<UserModel?>) -> Unit) {
        ref.addValueEventListener(object  : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                if(snapshot.exists()){
                    val allUsers = mutableListOf<UserModel>()
                    for(user in snapshot.children){
                        val data = user.getValue(UserModel::class.java)
                        if(data != null){
                            allUsers.add(data)
                        }
                    }
                    callback(true,"fetched",allUsers)
                } else {
                    callback(true,"No data",emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false,error.message,emptyList())
            }
        })
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut()
            callback(true,"Logout Successfull")
        }catch (e: Exception){
            callback(false ,e.toString())
        }
    }

    override fun addUser(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model).addOnCompleteListener {
            if(it.isSuccessful){
                callback(true, "User registered")
            }else{
                callback(false,"${it.exception?.message}")
            }
        }
    }

    override fun editProfile(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).updateChildren(model.toMap()).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Profile updated")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun deleteUser(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "User deleted")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun getAllTeachers(callback: (Boolean, String, List<UserModel?>) -> Unit) {
        ref.orderByChild("role").equalTo("teacher")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val teachers = mutableListOf<UserModel>()
                    for (item in snapshot.children) {
                        val data = item.getValue(UserModel::class.java)
                        if (data != null) {
                            teachers.add(data)
                        }
                    }
                    callback(true, "Fetched", teachers)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, error.message, emptyList())
                }
            })
    }

    override fun getPendingTeachers(callback: (Boolean, String, List<UserModel?>) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val pending = mutableListOf<UserModel>()
                for (item in snapshot.children) {
                    val data = item.getValue(UserModel::class.java)
                    if (data != null && !data.approved && (data.role == "teacher" || data.role == "student")) {
                        pending.add(data)
                    }
                }
                callback(true, "Fetched", pending)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }

    override fun approveTeacher(id: String, callback: (Boolean, String) -> Unit) {
        ref.child(id).child("approved").setValue(true).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Teacher approved")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun checkAdminExists(callback: (Boolean) -> Unit) {
        ref.orderByChild("role").equalTo("admin")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    callback(snapshot.exists() && snapshot.childrenCount > 0)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false)
                }
            })
    }

    override fun createManagedAccount(
        context: Context,
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        val secondaryApp = try {
            FirebaseApp.getInstance("Secondary")
        } catch (e: Exception) {
            FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, "Secondary")
        }
        val secondaryAuth = FirebaseAuth.getInstance(secondaryApp!!)

        secondaryAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = task.result?.user?.uid ?: ""
                    secondaryAuth.signOut()
                    callback(true, "Account created", uid)
                } else {
                    callback(false, "${task.exception?.message}", "")
                }
            }
    }

    override fun setBanStatus(id: String, banned: Boolean, callback: (Boolean, String) -> Unit) {
        ref.child(id).child("banned").setValue(banned).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, if (banned) "User banned" else "User unbanned")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }
}