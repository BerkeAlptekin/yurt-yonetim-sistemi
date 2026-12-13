# Use-Case Diyagramı — PRJ-2: Yurt Yönetim Sistemi

Bu belge, sistemdeki kullanıcı rollerini (**Öğrenci** ve **Yurt Personeli**), rol bazlı yetkilendirme sınırlarını (`ScreenType`) ve üç modülün tüm işlevlerini UML Use-Case yapısında gösterir.

## 1. Use-Case Diyagramı

```mermaid
flowchart LR
    OGR["Ogrenci (Aktör)"]
    PRS["Yurt Personeli (Aktör)"]

    subgraph SYS["PRJ-2: Yurt Yönetim Sistemi"]
        direction TB

        subgraph M1["1. Kişi: Kimlik & Kullanıcı Modülü"]
            UC_LOGIN(["Sisteme Giriş Yap (Kullanıcı Adı / E-posta / No)"])
            UC_LOGOUT(["Çıkış Yap"])
            UC_OGR_PROFIL(["Kendi Profilini Görüntüle ve Güncelle"])
            UC_OGR_PASS(["Şifre Değiştir"])
            UC_PRS_CRUD(["Öğrenci Kaydı Oluştur / Güncelle / Sil"])
            UC_PRS_LIST(["Öğrencileri Listele ve Ara"])
            UC_PRS_DETAY(["Öğrenci Detayı ve İzin Geçmişini Görüntüle"])
        end

        subgraph M2["2. Kişi: Oda & Yerleştirme Modülü"]
            UC_OGR_ODA(["Odam ve Oda Arkadaşlarımı Görüntüle"])
            UC_PRS_ODA(["Oda Oluştur / Güncelle / Ara"])
            UC_PRS_YER(["Öğrenci Yerleştir / Oda Değiştir"])
            UC_PRS_DOL(["Oda Doluluk Durumunu Görüntüle"])
        end

        subgraph M3["3. Kişi: İzin & Bildirim Modülü"]
            UC_OGR_IZIN_OL(["İzin Talebi Oluştur"])
            UC_OGR_IZIN_GEC(["İzinlerim ve Bildirimleri Görüntüle"])
            UC_PRS_IZIN_ONAY(["Bekleyen İzinleri İncele / Onayla / Reddet"])
            UC_PRS_RAPOR(["Tarih Aralığı İzinli Öğrenci Raporu Al"])
        end
    end

    OGR --> UC_LOGIN
    OGR --> UC_LOGOUT
    OGR --> UC_OGR_PROFIL
    OGR --> UC_OGR_PASS
    OGR --> UC_OGR_ODA
    OGR --> UC_OGR_IZIN_OL
    OGR --> UC_OGR_IZIN_GEC

    PRS --> UC_LOGIN
    PRS --> UC_LOGOUT
    PRS --> UC_PRS_CRUD
    PRS --> UC_PRS_LIST
    PRS --> UC_PRS_DETAY
    PRS --> UC_PRS_ODA
    PRS --> UC_PRS_YER
    PRS --> UC_PRS_DOL
    PRS --> UC_PRS_IZIN_ONAY
    PRS --> UC_PRS_RAPOR

    UC_PRS_DETAY -. "<<include>>" .-> UC_OGR_IZIN_GEC
    UC_PRS_YER -. "<<include>>" .-> UC_PRS_DOL
    UC_PRS_IZIN_ONAY -. "<<extend>> bildirim" .-> UC_OGR_IZIN_GEC
```

---

## 2. Rol Bazlı Yetkilendirme Matrisi (`ScreenType`)

| İşlev / Ekran (`ScreenType`) | Öğrenci (`Role.OGRENCI`) | Yurt Personeli (`Role.YURT_PERSONELI`) | Sorumlu Modül |
| :--- | :---: | :---: | :--- |
| Çoklu kimlik ile giriş & çıkış | Evet | Evet | 1. Kişi |
| `OGRENCI_PROFIL` (Kendi iletişim/adres & şifre) | Evet (yalnızca kendi kaydı) | Hayır (yönetim ekranından yönetir) | 1. Kişi |
| `OGRENCI_ODA_ARKADASLARIM` | Evet (yalnızca kendi odası) | Hayır | 2. Kişi |
| `OGRENCI_IZIN_OLUSTUR` | Evet | Hayır | 3. Kişi |
| `OGRENCI_IZIN_GECMISI` | Evet (yalnızca kendi izin/bildirimleri) | Hayır | 3. Kişi |
| `PERSONEL_OGRENCI_YONETIMI` (CRUD, arama, detay) | Engelli (`AuthorizationException`) | Evet | 1. Kişi |
| `PERSONEL_ODA_YONETIMI` | Engelli | Evet | 2. Kişi |
| `PERSONEL_YERLESTIRME` | Engelli | Evet | 2. Kişi |
| `PERSONEL_IZIN_ONAY` | Engelli | Evet | 3. Kişi |
| `PERSONEL_IZIN_RAPOR` | Engelli | Evet | 3. Kişi |
