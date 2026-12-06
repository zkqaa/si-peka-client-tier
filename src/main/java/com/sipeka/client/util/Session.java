package com.sipeka.client.util;

public class Session {
    private static int userId;
    private static String username;
    private static String nama;
    private static String role;
    private static boolean aksesKas = true;

    public static void setSession(int id, String user, String namaLengkap, String namaRole, boolean isAksesKas) {
        userId = id;
        username = user;
        nama = namaLengkap;
        role = namaRole;
        aksesKas = isAksesKas;
    }

    public static int getUserId() { return userId; }
    public static String getUsername() { return username; }
    public static String getNama() { return nama; }
    public static String getRole() { return role; }
    public static boolean hasAksesKas() { return aksesKas; }
}