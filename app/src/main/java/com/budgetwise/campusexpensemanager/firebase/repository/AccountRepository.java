package com.budgetwise.campusexpensemanager.firebase.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.budgetwise.campusexpensemanager.firebase.models.FirebaseAccount;

/**
 * AccountRepository - Repository quản lý tương tác với Firebase Database cho tài khoản
 * Chức năng chính:
 * - Thêm, sửa, xóa tài khoản trong Firebase
 * - Tìm kiếm tài khoản theo username, email, ID
 * - Kiểm tra tính duy nhất của username và email
 * - Quản lý thông tin tài khoản người dùng
 */
public class AccountRepository extends FirebaseRepository {
    // Tên collection chứa dữ liệu tài khoản trong Firebase
    private static final String COLLECTION_NAME = "accounts";
    
    /**
     * Thêm tài khoản mới vào Firebase Database
     * @param account Tài khoản cần thêm
     * @return Task<Void> kết quả thêm tài khoản
     */
    public Task<Void> insert(FirebaseAccount account) {
        DatabaseReference newAccountRef = getReference(COLLECTION_NAME).push();
        account.setId(newAccountRef.getKey());
        return newAccountRef.setValue(account);
    }
    
    /**
     * Tìm tài khoản theo username
     * @param username Tên đăng nhập cần tìm
     * @return Query để thực hiện tìm kiếm
     */
    public Query getAccountByUsername(String username) {
        return getQuery(COLLECTION_NAME)
                .orderByChild("username")
                .equalTo(username);
    }
    
    /**
     * Tìm tài khoản theo username và password (cho đăng nhập)
     * @param username Tên đăng nhập
     * @param password Mật khẩu
     * @return Query để thực hiện tìm kiếm
     */
    public Query getAccountByUsernameAndPassword(String username, String password) {
        return getQuery(COLLECTION_NAME)
                .orderByChild("username")
                .equalTo(username);
    }
    
    /**
     * Xóa tài khoản khỏi Firebase Database
     * @param account Tài khoản cần xóa
     * @return Task<Void> kết quả xóa tài khoản
     */
    public Task<Void> delete(FirebaseAccount account) {
        return getChildReference(COLLECTION_NAME, account.getId()).removeValue();
    }
    
    /**
     * Cập nhật thông tin tài khoản trong Firebase Database
     * @param account Tài khoản cần cập nhật
     * @return Task<Void> kết quả cập nhật tài khoản
     */
    public Task<Void> update(FirebaseAccount account) {
        return getChildReference(COLLECTION_NAME, account.getId()).setValue(account);
    }
    
    /**
     * Cập nhật email của tài khoản
     * @param accountId ID tài khoản
     * @param email Email mới
     * @return Task<Void> kết quả cập nhật email
     */
    public Task<Void> updateEmail(String accountId, String email) {
        return getChildReference(COLLECTION_NAME, accountId).child("email").setValue(email);
    }
    
    /**
     * Tìm tài khoản theo ID
     * @param accountId ID tài khoản cần tìm
     * @return Query để thực hiện tìm kiếm
     */
    public Query getAccountById(String accountId) {
        return getQuery(COLLECTION_NAME).orderByKey().equalTo(accountId);
    }
    
    /**
     * Tìm tài khoản theo email
     * @param email Email cần tìm
     * @return Query để thực hiện tìm kiếm
     */
    public Query getAccountByEmail(String email) {
        return getQuery(COLLECTION_NAME).orderByChild("email").equalTo(email);
    }
    
    /**
     * Kiểm tra tính duy nhất của email
     * Cho phép email thuộc về tài khoản hiện tại
     * @param email Email cần kiểm tra
     * @param currentAccountId ID tài khoản hiện tại
     * @return Task<Boolean> true nếu email duy nhất hoặc thuộc về tài khoản hiện tại
     */
    public Task<Boolean> isEmailUnique(String email, String currentAccountId) {
        return getAccountByEmail(email).get().continueWith(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                // Kiểm tra xem tài khoản tìm thấy có phải là tài khoản hiện tại không
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    String accountId = snapshot.getKey();
                    if (!accountId.equals(currentAccountId)) {
                        // Email tồn tại và thuộc về tài khoản khác
                        return false;
                    }
                }
            }
            return true; // Email duy nhất hoặc thuộc về tài khoản hiện tại
        });
    }
    
    /**
     * Kiểm tra tính duy nhất của username
     * @param username Username cần kiểm tra
     * @return Task<Boolean> true nếu username duy nhất
     */
    public Task<Boolean> isUsernameUnique(String username) {
        return getAccountByUsername(username).get().continueWith(task -> {
            return !(task.isSuccessful() && task.getResult().exists());
        });
    }
} 