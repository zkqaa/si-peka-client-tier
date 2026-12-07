package com.sipeka.client.view;

/**
 * Daftar menu sidebar. Menu dengan requiresAksesKas = true hanya tampil
 * untuk role yang memiliki flag akses_kas = TRUE (Administrator & Bendahara).
 */
public enum AppMenu {
    DASHBOARD("Dashboard", "Dashboard Utama", false),
    USER("1. Manajemen User", "Manajemen User", false),
    MASTER("2. Master Data", "Master Data", false),
    KOMPETISI("3. Kompetisi", "Kompetisi", false),
    PENGATURAN("4. Pengaturan", "Pengaturan", false),
    KAS("5. Transaksi & Kas", "Transaksi & Kas (Internal Panitia)", true),
    REPORT("6. Report (Laporan)", "Report / Laporan", false);

    private final String label;
    private final String title;
    private final boolean requiresAksesKas;

    AppMenu(String label, String title, boolean requiresAksesKas) {
        this.label = label;
        this.title = title;
        this.requiresAksesKas = requiresAksesKas;
    }

    public boolean isAllowed(boolean aksesKas) {
        return !requiresAksesKas || aksesKas;
    }

    // ===== Getter =====

    public String getLabel() {
        return label;
    }

    public String getTitle() {
        return title;
    }

    public boolean isRequiresAksesKas() {
        return requiresAksesKas;
    }
}
