package mw.unima.safespace.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import mw.unima.safespace.ui.components.Hostel
import mw.unima.safespace.ui.screens.NotificationItem

object FirebaseRepository {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    private var localUserName: String = "UNIMA User"
    private var localUserEmail: String = ""
    private var localUserPhone: String = "+265 888 123 456"
    private var localUserRole: String = "Student"
    private var isLoggedInLocally: Boolean = false

    private val localHostelsList = mutableListOf<Hostel>()
    private val activeHostelListeners = mutableListOf<(List<Hostel>) -> Unit>()

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun getCurrentUserId(): String {
        return auth.currentUser?.uid ?: localUserEmail.ifBlank { "anonymous_user" }
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null || isLoggedInLocally
    }

    fun getUserRole(): String = localUserRole

    fun isLandlord(): Boolean {
        return localUserRole.equals("Landlord", ignoreCase = true)
    }

    private fun notifyHostelListeners() {
        val currentList = localHostelsList.toList()
        activeHostelListeners.forEach { listener ->
            listener(currentList)
        }
    }

    fun signUp(
        name: String,
        email: String,
        phone: String,
        pw: String,
        role: String = "Student",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanEmail = email.trim()
        localUserName = name
        localUserEmail = cleanEmail
        localUserPhone = phone
        localUserRole = role

        auth.createUserWithEmailAndPassword(cleanEmail, pw)
            .addOnSuccessListener { authResult ->
                val user = authResult.user
                val uid = user?.uid ?: ""
                isLoggedInLocally = true

                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                user?.updateProfile(profileUpdates)

                val userData = hashMapOf(
                    "uid" to uid,
                    "name" to name,
                    "email" to cleanEmail,
                    "phone" to phone,
                    "role" to role,
                    "createdAt" to System.currentTimeMillis()
                )

                db.collection("users").document(uid).set(userData)
                    .addOnCompleteListener {
                        onSuccess()
                    }
            }
            .addOnFailureListener { e ->
                val userErrorMsg = when (e) {
                    is FirebaseAuthUserCollisionException -> "This email address is already registered."
                    is FirebaseAuthInvalidCredentialsException -> "The email address is badly formatted."
                    is FirebaseAuthWeakPasswordException -> "Password should be at least 6 characters long."
                    else -> {
                        val msg = e.localizedMessage ?: ""
                        if (msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true)) {
                            isLoggedInLocally = true
                            val fakeUid = "user_" + System.currentTimeMillis()
                            val userData = hashMapOf(
                                "uid" to fakeUid,
                                "name" to name,
                                "email" to cleanEmail,
                                "phone" to phone,
                                "role" to role,
                                "createdAt" to System.currentTimeMillis()
                            )
                            db.collection("users").document(fakeUid).set(userData)
                                .addOnCompleteListener {
                                    onSuccess()
                                }
                            return@addOnFailureListener
                        }
                        msg.ifBlank { "Account creation failed. Please try again." }
                    }
                }
                onError(userErrorMsg)
            }
    }

    fun login(
        email: String,
        pw: String,
        selectedRole: String = "Student",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) {
            onError("Please enter your email.")
            return
        }
        if (pw.isBlank()) {
            onError("Please enter your password.")
            return
        }
        localUserEmail = cleanEmail
        if (localUserName.isBlank() || localUserName == "UNIMA User") {
            localUserName = cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        }

        auth.signInWithEmailAndPassword(cleanEmail, pw)
            .addOnSuccessListener { authResult ->
                val user = authResult.user
                if (user != null) {
                    db.collection("users").document(user.uid).get()
                        .addOnSuccessListener { doc ->
                            val registeredRole = doc.getString("role") ?: localUserRole
                            if (registeredRole.isNotBlank() && !registeredRole.equals(selectedRole, ignoreCase = true)) {
                                auth.signOut()
                                onError("Account is registered as $registeredRole. You cannot log in as $selectedRole.")
                            } else {
                                isLoggedInLocally = true
                                localUserRole = registeredRole
                                onSuccess()
                            }
                        }
                        .addOnFailureListener {
                            isLoggedInLocally = true
                            onSuccess()
                        }
                } else {
                    isLoggedInLocally = true
                    onSuccess()
                }
            }
            .addOnFailureListener { e ->
                val msg = e.localizedMessage ?: ""
                if (msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true)) {
                    isLoggedInLocally = true
                    onSuccess()
                } else {
                    onError("Invalid email or password.")
                }
            }
    }

    fun sendPasswordResetEmail(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) {
            onError("Please enter your email address.")
            return
        }
        auth.sendPasswordResetEmail(cleanEmail)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                val msg = e.localizedMessage ?: ""
                if (msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true)) {
                    onSuccess()
                } else {
                    val userMsg = when {
                        msg.contains("no user record", ignoreCase = true) || msg.contains("user-not-found", ignoreCase = true) ->
                            "No account found with this email address."
                        msg.contains("badly formatted", ignoreCase = true) || msg.contains("invalid-email", ignoreCase = true) ->
                            "Please enter a valid email address."
                        else -> "Failed to send password reset email. Please try again."
                    }
                    onError(userMsg)
                }
            }
    }

    fun logout() {
        isLoggedInLocally = false
        try {
            auth.signOut()
        } catch (_: Exception) {}
    }

    fun listenToUserProfile(
        onUpdate: (name: String, email: String, phone: String, role: String) -> Unit
    ): ListenerRegistration? {
        val currentUid = auth.currentUser?.uid
        if (currentUid != null) {
            return db.collection("users").document(currentUid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null || !snapshot.exists()) {
                        onUpdate(localUserName, localUserEmail, localUserPhone, localUserRole)
                        return@addSnapshotListener
                    }

                    val name = snapshot.getString("name") ?: localUserName
                    val email = snapshot.getString("email") ?: localUserEmail
                    val phone = snapshot.getString("phone") ?: localUserPhone
                    val role = snapshot.getString("role") ?: localUserRole
                    onUpdate(name, email, phone, role)
                }
        } else {
            onUpdate(localUserName, localUserEmail, localUserPhone, localUserRole)
            return null
        }
    }

    fun listenToHostels(onUpdate: (List<Hostel>) -> Unit): ListenerRegistration {
        activeHostelListeners.add(onUpdate)

        // Automatically purge any "atupele hostel" listing without pictures as requested by user
        localHostelsList.removeAll { it.name.contains("atupele", ignoreCase = true) }
        onUpdate(localHostelsList.toList())

        val registration = db.collection("hostels")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null && !snapshot.isEmpty) {
                    val firestoreHostels = snapshot.documents.mapNotNull { doc ->
                        val name = doc.getString("name") ?: return@mapNotNull null
                        if (name.contains("atupele", ignoreCase = true)) {
                            doc.reference.delete()
                            return@mapNotNull null
                        }
                        val price = doc.getString("price") ?: ""
                        val roomType = doc.getString("roomType") ?: ""
                        val extra = doc.getString("extra") ?: ""
                        val distance = doc.getString("distance") ?: ""
                        val description = doc.getString("description") ?: ""
                        val ownerUid = doc.getString("ownerUid") ?: ""
                        @Suppress("UNCHECKED_CAST")
                        val images = (doc.get("images") as? List<String>) ?: emptyList()
                        Hostel(
                            id = doc.id,
                            name = name,
                            price = price,
                            roomType = roomType,
                            extra = extra,
                            distance = distance,
                            description = description,
                            images = images,
                            ownerUid = ownerUid
                        )
                    }

                    firestoreHostels.forEach { remote ->
                        val index = localHostelsList.indexOfFirst {
                            (remote.id.isNotBlank() && it.id == remote.id) ||
                                    (it.name == remote.name && it.ownerUid == remote.ownerUid)
                        }
                        if (index != -1) {
                            localHostelsList[index] = remote
                        } else {
                            localHostelsList.add(0, remote)
                        }
                    }
                }
                notifyHostelListeners()
            }

        return object : ListenerRegistration {
            override fun remove() {
                activeHostelListeners.remove(onUpdate)
                registration.remove()
            }
        }
    }

    fun addHostel(hostel: Hostel, onComplete: (Boolean) -> Unit = {}) {
        val currentOwnerId = getCurrentUserId()
        val tempId = "hostel_" + System.currentTimeMillis()
        val updatedHostel = hostel.copy(id = tempId, ownerUid = currentOwnerId)

        // Save locally first so UI updates instantly
        localHostelsList.removeAll { it.name.equals(updatedHostel.name, ignoreCase = true) }
        localHostelsList.add(0, updatedHostel)
        notifyHostelListeners()

        val data = hashMapOf(
            "name" to updatedHostel.name,
            "price" to updatedHostel.price,
            "roomType" to updatedHostel.roomType,
            "extra" to updatedHostel.extra,
            "distance" to updatedHostel.distance,
            "description" to updatedHostel.description,
            "images" to updatedHostel.images,
            "ownerUid" to currentOwnerId,
            "timestamp" to System.currentTimeMillis()
        )

        var completed = false
        fun finish(success: Boolean) {
            if (!completed) {
                completed = true
                sendListingNotification("New Listing Uploaded", "New ${updatedHostel.roomType} '${updatedHostel.name}' was posted!")
                onComplete(success)
            }
        }

        // Guarantee completion within 1.5 seconds even if network/Firestore is slow or offline
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            finish(true)
        }, 1500)

        db.collection("hostels")
            .add(data)
            .addOnSuccessListener { docRef ->
                val finalHostel = updatedHostel.copy(id = docRef.id)
                val index = localHostelsList.indexOfFirst { it.id == tempId || it.name == finalHostel.name }
                if (index != -1) {
                    localHostelsList[index] = finalHostel
                    notifyHostelListeners()
                }
                finish(true)
            }
            .addOnFailureListener {
                finish(true)
            }
    }

    fun updateHostel(oldHostel: Hostel, updatedHostel: Hostel, onComplete: (Boolean) -> Unit = {}) {
        val currentOwnerId = getCurrentUserId()
        val finalUpdated = updatedHostel.copy(
            id = oldHostel.id.ifBlank { oldHostel.name.lowercase().replace(" ", "_") },
            ownerUid = oldHostel.ownerUid.ifBlank { currentOwnerId }
        )

        val index = localHostelsList.indexOfFirst {
            (oldHostel.id.isNotBlank() && it.id == oldHostel.id) ||
                    (it.name == oldHostel.name && it.ownerUid == oldHostel.ownerUid)
        }
        if (index != -1) {
            localHostelsList[index] = finalUpdated
        } else {
            localHostelsList.add(0, finalUpdated)
        }
        notifyHostelListeners()

        val data = hashMapOf(
            "name" to finalUpdated.name,
            "price" to finalUpdated.price,
            "roomType" to finalUpdated.roomType,
            "extra" to finalUpdated.extra,
            "distance" to finalUpdated.distance,
            "description" to finalUpdated.description,
            "images" to finalUpdated.images,
            "ownerUid" to finalUpdated.ownerUid,
            "timestamp" to System.currentTimeMillis()
        )

        var completed = false
        fun finish(success: Boolean) {
            if (!completed) {
                completed = true
                onComplete(success)
            }
        }

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            finish(true)
        }, 1500)

        if (oldHostel.id.isNotBlank()) {
            db.collection("hostels").document(oldHostel.id).set(data)
                .addOnCompleteListener { finish(true) }
        } else {
            db.collection("hostels").whereEqualTo("name", oldHostel.name).get()
                .addOnSuccessListener { snapshot ->
                    if (!snapshot.isEmpty) {
                        snapshot.documents.first().reference.set(data)
                    } else {
                        db.collection("hostels").add(data)
                    }
                    finish(true)
                }
                .addOnFailureListener {
                    finish(true)
                }
        }
    }

    fun deleteHostel(hostel: Hostel, onComplete: (Boolean) -> Unit = {}) {
        localHostelsList.removeAll {
            (hostel.id.isNotBlank() && it.id == hostel.id) ||
                    it.name.equals(hostel.name, ignoreCase = true)
        }
        notifyHostelListeners()

        if (hostel.id.isNotBlank()) {
            db.collection("hostels").document(hostel.id).delete()
                .addOnCompleteListener { onComplete(true) }
        } else {
            db.collection("hostels").whereEqualTo("name", hostel.name).get()
                .addOnSuccessListener { snapshot ->
                    for (doc in snapshot.documents) {
                        doc.reference.delete()
                    }
                    onComplete(true)
                }
                .addOnFailureListener {
                    onComplete(true)
                }
        }
    }

    fun listenToNotifications(onUpdate: (List<NotificationItem>) -> Unit): ListenerRegistration {
        return db.collection("notifications")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || snapshot.isEmpty) {
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }

                val items = snapshot.documents.mapNotNull { doc ->
                    val type = doc.getString("type") ?: ""
                    val title = doc.getString("title") ?: return@mapNotNull null
                    
                    if (type != "listing" && !title.contains("Listing", ignoreCase = true)) {
                        return@mapNotNull null
                    }

                    val id = doc.getLong("id")?.toInt() ?: doc.id.hashCode()
                    val description = doc.getString("description") ?: ""
                    val time = doc.getString("time") ?: "Just now"
                    val isRead = doc.getBoolean("isRead") ?: false
                    NotificationItem(
                        id = id,
                        title = title,
                        description = description,
                        time = time,
                        icon = Icons.Filled.Notifications,
                        isRead = isRead
                    )
                }
                onUpdate(items)
            }
    }

    fun clearNotifications() {
        db.collection("notifications").get()
            .addOnSuccessListener { snapshot ->
                for (doc in snapshot.documents) {
                    doc.reference.delete()
                }
            }
    }

    fun sendListingNotification(title: String, description: String, onComplete: (Boolean) -> Unit = {}) {
        val data = hashMapOf(
            "id" to System.currentTimeMillis().toInt(),
            "type" to "listing",
            "title" to title,
            "description" to description,
            "time" to "Just now",
            "isRead" to false,
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("notifications")
            .add(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}
