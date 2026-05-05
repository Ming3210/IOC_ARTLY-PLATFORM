package com.artly.backend.utils.db;

import com.artly.backend.model.entity.*;
import com.artly.backend.utils.enums.*;
import com.artly.backend.repository.*;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import net.datafaker.Faker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
// @Profile("dev") // bỏ comment khi muốn bật theo profile
public class DatabaseSeeder implements CommandLineRunner {
    @Autowired ArtworkImageService imageService;
    private List<ArtworkImageService.NormalizedPost> postPool = new ArrayList<>();
    @Autowired
    UserRepository userRepo;
    @Autowired
    ArtworkRepository artworkRepo;
    @Autowired
    ArtworkPageRepository pageRepo;
    @Autowired
    TagRepository tagRepo;
    @Autowired
    ArtworkTagRepository artworkTagRepo;
    @Autowired
    CategoryRepository categoryRepo;
    @Autowired
    FollowRepository followRepo;
    @Autowired
    ArtworkLikeRepository likeRepo;
    @Autowired
    CommentRepository commentRepo;
    @Autowired
    SeriesRepository seriesRepo;
    @Autowired
    EntityManagerFactory emFactory;
    @Autowired
    ArtworkViewRepository artworkViewRepo;

    private final Faker faker = new Faker(new Locale("en"));
    private final Random random = new Random();

    @PostConstruct
    public void test() {
        System.out.println("🔥 Seeder bean CREATED");
    }

    @Override
    public void run(String... args) {
         if (userRepo.count() > 0) {
         System.out.println("⚠️ Data đã tồn tại, skip seed.");
         return;
         }

        System.out.println("📡 Fetching Pool (Unsplash + Danbooru)...");
        postPool = imageService.fetchPool(300); 
        Collections.shuffle(postPool); // Trộn ngẫu nhiên kho ảnh
        System.out.println("✅ Fetch và xáo trộn xong " + postPool.size() + " posts");

        try {
            seedCategories();
            seedTags();
            seedUsers(50);
            seedArtworks(150);
            seedMangaArtworks(30);
            seedIllustrationSets(20);
            seedArtworkViews(666);
            seedSeries();
            seedSocial();
            System.out.println("✅ Seed xong!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= CLEAR =================
    private void clearAll() {
        EntityManager em = emFactory.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createNativeQuery("""
                        TRUNCATE TABLE
                            comments,
                            artwork_likes,
                            follows,
                            artwork_tags,
                            artwork_pages,
                            artworks,
                            series,
                            tags,
                            categories,
                            users
                        RESTART IDENTITY CASCADE
                    """).executeUpdate();
            tx.commit();
            System.out.println("🗑️  Đã xóa sạch toàn bộ data");
        } catch (Exception e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ================= CATEGORIES =================
    private void seedCategories() {
        List<String[]> cats = List.of(
                new String[] { "illustration", "Minh họa", "Illustration", "イラスト" },
                new String[] { "fan-art", "Fan Art", "Fan Art", "ファンアート" },
                new String[] { "original-character", "Nhân vật gốc", "Original Character", "オリジナルキャラ" },
                new String[] { "manga", "Manga / Truyện", "Manga", "マンガ" },
                new String[] { "concept-art", "Concept Art", "Concept Art", "コンセプトアート" },
                new String[] { "pixel-art", "Pixel Art", "Pixel Art", "ドット絵" },
                new String[] { "photography", "Nhiếp ảnh", "Photography", "写真" },
                new String[] { "3d-art", "Nghệ thuật 3D", "3D Art", "3Dアート" });

        List<Category> categories = IntStream.range(0, cats.size()).mapToObj(i -> {
            String[] c = cats.get(i);
            Category cat = new Category();
            cat.setSlug(c[0]);
            cat.setNameVi(c[1]);
            cat.setNameEn(c[2]);
            cat.setNameJa(c[3]);
            cat.setSortOrder(i);
            cat.setActive(true);
            return cat;
        }).collect(Collectors.toList());

        categoryRepo.saveAll(categories);
        System.out.println("📂 Seeded " + categories.size() + " categories");
    }

    // ================= TAGS =================
    private void seedTags() {
        List<Object[]> tagData = List.of(
                new Object[] { "landscape", "Phong cảnh", "Landscape", "風景", TagCat.GENERAL },
                new Object[] { "portrait", "Chân dung", "Portrait", "ポートレート", TagCat.GENERAL },
                new Object[] { "fantasy", "Giả tưởng", "Fantasy", "ファンタジー", TagCat.GENERAL },
                new Object[] { "sci-fi", "Khoa học viễn tưởng", "Sci-Fi", "SF", TagCat.GENERAL },
                new Object[] { "anime", "Anime", "Anime", "アニメ", TagCat.GENERAL },
                new Object[] { "cute", "Dễ thương", "Cute", "かわいい", TagCat.GENERAL },
                new Object[] { "dark", "Tối tăm", "Dark", "ダーク", TagCat.GENERAL },
                new Object[] { "colorful", "Nhiều màu sắc", "Colorful", "カラフル", TagCat.GENERAL },
                new Object[] { "monochrome", "Đơn sắc", "Monochrome", "モノクロ", TagCat.GENERAL },
                new Object[] { "digital-art", "Nghệ thuật số", "Digital Art", "デジタルアート", TagCat.GENERAL },
                new Object[] { "traditional-art", "Nghệ thuật truyền thống", "Traditional Art", "伝統アート",
                        TagCat.GENERAL },
                new Object[] { "character-design", "Thiết kế nhân vật", "Character Design", "キャラデザ", TagCat.GENERAL },
                new Object[] { "environment", "Môi trường", "Environment", "環境", TagCat.GENERAL },
                new Object[] { "creature", "Sinh vật", "Creature", "クリーチャー", TagCat.GENERAL },
                new Object[] { "mythology", "Thần thoại", "Mythology", "神話", TagCat.GENERAL },
                new Object[] { "cyberpunk", "Cyberpunk", "Cyberpunk", "サイバーパンク", TagCat.GENERAL },
                new Object[] { "watercolor", "Màu nước", "Watercolor", "水彩", TagCat.GENERAL },
                new Object[] { "sketch", "Phác thảo", "Sketch", "スケッチ", TagCat.GENERAL },
                new Object[] { "chibi", "Chibi", "Chibi", "ちび", TagCat.GENERAL },
                new Object[] { "original-character", "Nhân vật gốc", "Original Character", "オリキャラ", TagCat.GENERAL },
                new Object[] { "tranh-mau-nuoc", "Tranh màu nước", "Watercolor Painting", "水彩画", TagCat.GENERAL },
                new Object[] { "minh-hoa-sach", "Minh họa sách", "Book Illustration", "絵本", TagCat.GENERAL },
                new Object[] { "nghe-thuat-duong-pho", "Nghệ thuật đường phố", "Street Art", "ストリートアート",
                        TagCat.GENERAL });

        List<Tag> tags = tagData.stream().map(t -> {
            Tag tag = new Tag();
            tag.setSlug((String) t[0]);
            tag.setNameVi((String) t[1]);
            tag.setNameEn((String) t[2]);
            tag.setNameJa((String) t[3]);
            tag.setTagCategory((TagCat) t[4]);
            tag.setArtworkCount(0);
            tag.setLocked(false);
            return tag;
        }).collect(Collectors.toList());

        tagRepo.saveAll(tags);
        System.out.println("🏷️  Seeded " + tags.size() + " tags");
    }

    // ================= USERS =================
    private void seedUsers(int count) {
        String[] prefixes = { "sakura", "midnight", "pixel", "neon", "lunar",
                "crystal", "shadow", "aurora", "phantom", "void" };
        String[] suffixes = { "_art", "_draw", "_pen", "_brush", "_ink",
                "_studio", "draws", "arts", "_works", "42" };

        List<User> users = IntStream.range(0, count).mapToObj(i -> {
            User u = new User();
            u.setUsername(prefixes[random.nextInt(prefixes.length)]
                    + suffixes[random.nextInt(suffixes.length)]
                    + "_" + i);
            u.setDisplayName(faker.name().fullName());
            u.setEmail("user" + i + "@artly.test");
            u.setPasswordHash("$2a$12$K8GpSyFVPnMeNop9V4D5ruXenbuBCKVgFxbDpTNF5MFB2XAMfFqOe");
            u.setBio(faker.lorem().paragraph(2));
            u.setAvatarUrl("https://picsum.photos/id/" + (random.nextInt(70) + 10) + "/200/200");
            u.setEmailVerified(true);
            u.setStatus(UserStatus.ACTIVE);
            u.setRole(i < 2 ? UserRole.ADMIN : i < 5 ? UserRole.MODERATOR : UserRole.USER);
            return u;
        }).collect(Collectors.toList());

        userRepo.saveAll(users);
        System.out.println("👤 Seeded " + users.size() + " users");
    }

    // ================= ARTWORKS (đơn, 1 trang) =================
    private void seedArtworks(int count) {
        List<User> users = userRepo.findAll();
        List<Tag> tags = tagRepo.findAll();
        List<Category> categories = categoryRepo.findAll();

        for (int i = 0; i < count; i++) {
            User artist = users.get(random.nextInt(users.size()));

            ArtworkImageService.NormalizedPost post = postPool.isEmpty()
                    ? null
                    : postPool.get(i % postPool.size());

            String thumbUrl = post != null
                    ? post.largeUrl()
                    : "https://picsum.photos/id/" + (random.nextInt(900) + 100) + "/540/540";

            String microUrl = post != null
                    ? post.thumbUrl()
                    : thumbUrl.replace("540/540", "100/100");

            int width  = post != null ? post.width()  : 1080;
            int height = post != null ? post.height() : 1080;

            String title = (post != null && !post.tagString().isBlank())
                    ? capitalize(post.tagString().split(" ")[0].replace("_", " ")) + " #" + (i + 1)
                    : "Artwork #" + (i + 1);

            Artwork artwork = new Artwork();
            artwork.setAuthor(artist);
            artwork.setTitle(title);
            artwork.setDescription(faker.lorem().paragraph(2));
            artwork.setArtworkType(ArtworkType.ILLUSTRATION);
            artwork.setAgeRating(AgeRating.ALL_AGES);
            artwork.setVisibility(Visibility.PUBLIC);
            artwork.setStatus(ArtworkStatus.ACTIVE);
            artwork.setCategory(categories.get(random.nextInt(categories.size())));
            artwork.setAllowComment(true);
            artwork.setAllowDownload(false);
            artwork.setAiGenerated(false);
            artwork.setOriginal(true);
            artwork.setPageCount((short) 1);
            artwork.setCoverPageIdx((short) 0);
            artwork.setLikeCount(post != null ? post.likeCount() : random.nextInt(5000));
            artwork.setViewCount(post != null ? post.likeCount() * (random.nextInt(8) + 1) + 100
                    : random.nextInt(50000));
            artwork.setBookmarkCount(random.nextInt(500));
            artwork.setCommentCount(0);
            artwork.setArtworkUrl(thumbUrl);
            artwork.setPublishedAt(randomPastDate(180));

            Artwork saved = artworkRepo.save(artwork);

            // ArtworkPage
            ArtworkPage page = new ArtworkPage();
            page.setArtwork(saved);
            page.setPageIndex((short) 0);
            page.setFileKey("artly/seed/" + (post != null ? post.source() : "picsum") + "_" + (post != null ? post.id() : i));
            page.setThumbKey(thumbUrl);
            page.setMicroKey(microUrl);
            page.setWidth(width);
            page.setHeight(height);
            page.setFileSize(0L);
            page.setMimeType("image/jpeg");
            pageRepo.save(page);

            // Tags — Danbooru có tag_string khớp slug, Unsplash dùng fallback random
            if (post != null) {
                Set<String> postTags = Set.of(post.tagString().split(" "));

                List<Tag> matched = tags.stream()
                        .filter(t -> postTags.contains(t.getSlug()))
                        .limit(8)
                        .collect(Collectors.toList());

                // Unsplash thường không match slug nào → random tags thay thế
                if (matched.isEmpty()) {
                    List<Tag> shuffled = new ArrayList<>(tags);
                    Collections.shuffle(shuffled);
                    matched = shuffled.stream().limit(random.nextInt(4) + 2).collect(Collectors.toList());
                }

                matched.forEach(tag -> {
                    ArtworkTagId atId = new ArtworkTagId(saved.getId(), tag.getId());
                    ArtworkTag at = new ArtworkTag();
                    at.setId(atId);
                    at.setArtwork(saved);
                    at.setTag(tag);
                    at.setCreatedAt(OffsetDateTime.now());
                    artworkTagRepo.save(at);
                });
            }
        }
        System.out.println("🎨 Seeded " + count + " artworks (Unsplash + Danbooru)");
    }

    // Thêm helper
    private String capitalize(String s) {
        if (s == null || s.isEmpty())
            return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ================= MANGA ARTWORKS (nhiều trang) =================
    private void seedMangaArtworks(int count) {
        List<User> users = userRepo.findAll();
        List<Tag> allTags = tagRepo.findAll();
        List<Category> categories = categoryRepo.findAll();

        record MangaTemplate(String title, int pages) {}
        List<MangaTemplate> templates = List.of(
                new MangaTemplate("Ánh Trăng Thành Phố", 8),
                new MangaTemplate("Spirit Fox Chronicle", 12),
                new MangaTemplate("Cyberpunk Dreams", 6),
                new MangaTemplate("Sakura Dojo", 15),
                new MangaTemplate("Dragon Knight Vol.2", 20),
                new MangaTemplate("Silent Ocean", 4));

        for (int i = 0; i < count; i++) {
            MangaTemplate tmpl = templates.get(i % templates.size());
            User artist = users.get(random.nextInt(users.size()));

            // Chuẩn bị post cho trang bìa (trang 0)
            int firstPageIdx = postPool.isEmpty() ? 0 : (i * tmpl.pages()) % postPool.size();
            ArtworkImageService.NormalizedPost coverPost = postPool.isEmpty()
                    ? null
                    : postPool.get(firstPageIdx);

            Artwork artwork = new Artwork();
            artwork.setAuthor(artist);
            artwork.setTitle(tmpl.title() + " — Chapter " + (i / templates.size() + 1));
            artwork.setDescription(faker.lorem().paragraph(2));
            artwork.setArtworkType(ArtworkType.MANGA);
            artwork.setAgeRating(AgeRating.ALL_AGES);
            artwork.setVisibility(Visibility.PUBLIC);
            artwork.setStatus(ArtworkStatus.ACTIVE);
            artwork.setCategory(categories.get(random.nextInt(categories.size())));
            artwork.setAllowComment(true);
            artwork.setAllowDownload(false);
            artwork.setAiGenerated(false);
            artwork.setOriginal(true);
            artwork.setPageCount((short) tmpl.pages());
            artwork.setCoverPageIdx((short) 0);
            artwork.setViewCount(random.nextInt(30000) + 500);
            artwork.setLikeCount(0);
            artwork.setBookmarkCount(random.nextInt(500));
            artwork.setCommentCount(0);
            artwork.setPublishedAt(randomPastDate(180));
            artwork.setArtworkUrl(coverPost != null
                    ? coverPost.largeUrl()
                    : "https://picsum.photos/seed/manga_" + i + "_0/800/1150");

            Artwork saved = artworkRepo.save(artwork);

            // Pages
            int baseId = (i * 20 + 100) % 900;
            for (int p = 0; p < tmpl.pages(); p++) {
                int postIdx = postPool.isEmpty() ? 0 : (i * tmpl.pages() + p) % postPool.size();
                ArtworkImageService.NormalizedPost postForPage = postPool.isEmpty()
                        ? null
                        : postPool.get(postIdx);

                String pageThumb = postForPage != null
                        ? postForPage.largeUrl()
                        : "https://picsum.photos/seed/manga_" + i + "_" + p + "/800/1150";

                String pageMicro = postForPage != null
                        ? postForPage.thumbUrl()
                        : "https://picsum.photos/seed/manga_" + i + "_" + p + "/100/144";

                ArtworkPage page = new ArtworkPage();
                page.setArtwork(saved);
                page.setPageIndex((short) p);
                page.setFileKey("artly/seed/manga_" + saved.getId() + "_p" + p);
                page.setThumbKey(pageThumb);
                page.setMicroKey(pageMicro);
                page.setWidth(postForPage != null ? postForPage.width() : 800);
                page.setHeight(postForPage != null ? postForPage.height() : 1150);
                page.setFileSize(0L);
                page.setMimeType("image/jpeg");
                pageRepo.save(page);
            }

            // Tags ngẫu nhiên
            List<Tag> shuffled = new ArrayList<>(allTags);
            Collections.shuffle(shuffled);
            shuffled.stream().limit(random.nextInt(3) + 3).forEach(tag -> {
                ArtworkTagId atId = new ArtworkTagId(saved.getId(), tag.getId());
                ArtworkTag at = new ArtworkTag();
                at.setId(atId);
                at.setArtwork(saved);
                at.setTag(tag);
                at.setCreatedAt(OffsetDateTime.now());
                artworkTagRepo.save(at);
            });
        }
        System.out.println("📖 Seeded " + count + " manga artworks");
    }

    // ================= ILLUSTRATION SETS (album nhiều trang) =================
    private void seedIllustrationSets(int count) {
        List<User> users = userRepo.findAll();
        List<Tag> allTags = tagRepo.findAll();
        List<Category> categories = categoryRepo.findAll();

        record AlbumTemplate(String title, int pages, boolean grayscale) {
        }
        List<AlbumTemplate> albums = List.of(
                new AlbumTemplate("Character Design Sheet — Aria", 4, false),
                new AlbumTemplate("Hanoi Streets Photography", 6, false),
                new AlbumTemplate("Creature Concept Art Vol.1", 3, true),
                new AlbumTemplate("Environment Studies", 5, false),
                new AlbumTemplate("Expression Sheet — Chibi Ver.", 6, false),
                new AlbumTemplate("Landscape Sketches", 8, true));

        for (int i = 0; i < count; i++) {
            AlbumTemplate tmpl = albums.get(i % albums.size());
            User artist = users.get(random.nextInt(users.size()));

            Artwork artwork = new Artwork();
            artwork.setAuthor(artist);
            artwork.setTitle(tmpl.title() + (i >= albums.size() ? " Vol." + (i / albums.size() + 1) : ""));
            artwork.setDescription(faker.lorem().paragraph(2));
            artwork.setArtworkType(ArtworkType.ILLUSTRATION);
            artwork.setAgeRating(AgeRating.ALL_AGES);
            artwork.setVisibility(Visibility.PUBLIC);
            artwork.setStatus(ArtworkStatus.ACTIVE);
            artwork.setCategory(categories.get(random.nextInt(categories.size())));
            artwork.setAllowComment(true);
            artwork.setAllowDownload(false);
            artwork.setAiGenerated(false);
            artwork.setOriginal(true);
            artwork.setPageCount((short) tmpl.pages());
            artwork.setCoverPageIdx((short) 0);
            artwork.setViewCount(random.nextInt(20000));
            artwork.setLikeCount(0);
            artwork.setBookmarkCount(random.nextInt(300));
            artwork.setCommentCount(0);
            artwork.setPublishedAt(randomPastDate(90));
            Artwork saved = artworkRepo.save(artwork);

            // Pages
            int[] picsumSeeds = { 10, 20, 30, 40, 50, 60, 70, 80 };
            for (int p = 0; p < tmpl.pages(); p++) {
                boolean isLandscape = p % 2 == 0;
                int w = isLandscape ? 1200 : 800;
                int h = isLandscape ? 800 : 1200;
                String gray = tmpl.grayscale() ? "?grayscale" : "";
                String uniqueSeed = "album_" + i + "_" + p;

                ArtworkPage page = new ArtworkPage();
                page.setArtwork(saved);
                page.setPageIndex((short) p);
                page.setFileKey("artly/seed/album_" + saved.getId() + "_p" + p);
                page.setThumbKey("https://picsum.photos/seed/" + uniqueSeed + "/" + w + "/" + h + gray);
                page.setMicroKey("https://picsum.photos/seed/" + uniqueSeed + "/100/100" + gray);
                page.setWidth(w);
                page.setHeight(h);
                page.setFileSize(0L);
                page.setMimeType("image/jpeg");
                pageRepo.save(page);
            }

            // Tags
            List<Tag> shuffled = new ArrayList<>(allTags);
            Collections.shuffle(shuffled);
            shuffled.stream().limit(random.nextInt(4) + 2).forEach(tag -> {
                ArtworkTagId atId = new ArtworkTagId(saved.getId(), tag.getId());
                ArtworkTag at = new ArtworkTag();
                at.setId(atId);
                at.setArtwork(saved);
                at.setTag(tag);
                at.setCreatedAt(OffsetDateTime.now());
                artworkTagRepo.save(at);
            });
        }
        System.out.println("🖼️  Seeded " + count + " illustration sets");
    }

    private void seedArtworkViews(int count) {
        List<Artwork> artworks = artworkRepo.findAll();
        List<User> users = userRepo.findAll();

        for (int i = 0; i < count; i++) {
            Artwork artwork = artworks.get(random.nextInt(artworks.size()));

            // 70% có user, 30% anonymous
            User user = random.nextInt(10) < 7
                    ? users.get(random.nextInt(users.size()))
                    : null;

            ArtworkView view = new ArtworkView();
            view.setArtwork(artwork);
            view.setUser(user);
            // sessionHash: giả lập fingerprint 64 chars
            view.setSessionHash(UUID.randomUUID().toString().replace("-", "") +
                    UUID.randomUUID().toString().replace("-", ""));
            // viewedAt: ngẫu nhiên trong 90 ngày qua
            view.setViewedAt(LocalDate.now().minusDays(random.nextInt(90)));
            view.setCreatedAt(OffsetDateTime.now());

            artworkViewRepo.save(view);
        }
        System.out.println("👁️  Seeded " + count + " artwork views");
    }

    // ================= SERIES =================
    private void seedSeries() {
        List<User> users = userRepo.findAll();
        List<Category> categories = categoryRepo.findAll();
        List<Tag> allTags = tagRepo.findAll();

        record SeriesData(String title, String desc, int chapterCount) {
        }
        List<SeriesData> seriesList = List.of(
                new SeriesData("Moonlight Chronicles", "Câu chuyện về một thám tử trong thành phố không ngủ.", 5),
                new SeriesData("Spirit Hunters", "Nhóm thợ săn linh hồn trong thế giới fantasy hiện đại.", 8),
                new SeriesData("Neo Saigon 2077", "Cyberpunk tại Sài Gòn tương lai.", 4),
                new SeriesData("Chibi World Adventures", "Các nhân vật chibi trong thế giới kỳ diệu.", 6));

        for (SeriesData sd : seriesList) {
            User artist = users.get(random.nextInt(users.size()));

            Series series = new Series();
            series.setUser(artist); // Series dùng setUser (field là user)
            series.setTitle(sd.title());
            series.setDescription(sd.desc());
            series.setComplete(false); // isComplete → setComplete (Lombok)
            series.setArtworkCount(sd.chapterCount());
            series.setCoverUrl("https://picsum.photos/id/" + (random.nextInt(200) + 100) + "/300/400");
            seriesRepo.save(series);

            for (int ch = 1; ch <= sd.chapterCount(); ch++) {
                Artwork chapter = new Artwork();
                chapter.setAuthor(artist); // Artwork dùng setAuthor
                chapter.setTitle(sd.title() + " — Chapter " + ch);
                chapter.setDescription("Chapter " + ch + " của series " + sd.title());
                chapter.setArtworkType(ArtworkType.MANGA);
                chapter.setSeries(series);
                chapter.setSeriesOrder(ch);
                chapter.setStatus(ArtworkStatus.ACTIVE);
                chapter.setVisibility(Visibility.PUBLIC);
                chapter.setAgeRating(AgeRating.ALL_AGES);
                chapter.setCategory(categories.get(random.nextInt(categories.size())));
                chapter.setAllowComment(true);
                chapter.setAllowDownload(false);
                chapter.setAiGenerated(false);
                chapter.setOriginal(true);
                short pageCount = (short) (random.nextInt(10) + 8);
                chapter.setPageCount(pageCount);
                chapter.setCoverPageIdx((short) 0);
                chapter.setViewCount(random.nextInt(20000));
                chapter.setLikeCount(0);
                chapter.setBookmarkCount(0);
                chapter.setCommentCount(0);
                // Chapter sau đăng muộn hơn
                chapter.setPublishedAt(OffsetDateTime.now().minusDays((sd.chapterCount() - ch) * 7L));
                Artwork savedChapter = artworkRepo.save(chapter);

                // Pages cho chapter
                for (int p = 0; p < pageCount; p++) {
                    int seed = ch * 100 + p;
                    ArtworkPage page = new ArtworkPage();
                    page.setArtwork(savedChapter);
                    page.setPageIndex((short) p);
                    page.setFileKey("artly/seed/series_" + savedChapter.getId() + "_ch" + ch + "_p" + p);
                    page.setThumbKey("https://picsum.photos/seed/series_" + savedChapter.getId() + "_" + p + "/800/1150");
                    page.setMicroKey("https://picsum.photos/seed/series_" + savedChapter.getId() + "_" + p + "/100/144");
                    page.setWidth(800);
                    page.setHeight(1150);
                    page.setFileSize(0L);
                    page.setMimeType("image/jpeg");
                    pageRepo.save(page);
                }

                // Tags cho chapter
                List<Tag> shuffled = new ArrayList<>(allTags);
                Collections.shuffle(shuffled);
                shuffled.stream().limit(3).forEach(tag -> {
                    ArtworkTagId atId = new ArtworkTagId(savedChapter.getId(), tag.getId());
                    ArtworkTag at = new ArtworkTag();
                    at.setId(atId);
                    at.setArtwork(savedChapter);
                    at.setTag(tag);
                    at.setCreatedAt(OffsetDateTime.now());
                    artworkTagRepo.save(at);
                });
            }
        }
        System.out.println("📚 Seeded " + seriesList.size() + " series");
    }

    // ================= SOCIAL =================
    private void seedSocial() {
        List<User> users = userRepo.findAll();
        List<Artwork> artworks = artworkRepo.findAll();

        // Follow
        for (User follower : users) {
            List<User> shuffled = new ArrayList<>(users);
            Collections.shuffle(shuffled);
            shuffled.stream()
                    .filter(u -> !u.getId().equals(follower.getId()))
                    .limit(random.nextInt(11) + 5)
                    .forEach(following -> {
                        Follow f = new Follow();
                        f.setId(new FollowId(follower.getId(), following.getId()));
                        f.setFollower(follower);
                        f.setFollowing(following);
                        f.setCreatedAt(OffsetDateTime.now());
                        followRepo.save(f);
                    });
        }
        System.out.println("👥 Seeded follows");

        // Like
        for (Artwork artwork : artworks) {
            int maxLikes = Math.min(users.size(), 491);
            int likeCount = random.nextInt(maxLikes) + 1;
            List<User> shuffled = new ArrayList<>(users);
            Collections.shuffle(shuffled);
            shuffled.stream().limit(likeCount).forEach(u -> {
                ArtworkLike like = new ArtworkLike();
                like.setId(new ArtworkLikeId(u.getId(), artwork.getId()));
                like.setUser(u);
                like.setArtwork(artwork);
                like.setCreatedAt(OffsetDateTime.now());
                likeRepo.save(like);
            });
            artwork.setLikeCount(likeCount);
            artworkRepo.save(artwork);
        }
        System.out.println("❤️  Seeded likes");

        // Comment
        String[] comments = {
                "Đẹp quá! Style của bạn rất độc đáo.",
                "Màu sắc tuyệt vời, tôi thích phần background.",
                "Wow, bao lâu bạn vẽ xong tác phẩm này?",
                "Favorite! Keep up the great work!",
                "The lighting in this piece is incredible.",
                "Bạn dùng tool gì để vẽ vậy?",
                "This is so beautiful, love the composition!",
                "Cảm ơn bạn đã chia sẻ tác phẩm này!",
                "Amazing detail work here.",
                "Tôi đã bookmark cái này rồi, thật sự rất ấn tượng."
        };

        for (Artwork artwork : artworks) {
            int commentCount = random.nextInt(8);
            for (int c = 0; c < commentCount; c++) {
                Comment comment = new Comment();
                comment.setArtwork(artwork);
                comment.setUser(users.get(random.nextInt(users.size())));
                comment.setContent(comments[random.nextInt(comments.length)]);
                comment.setStatus(CommentStatus.ACTIVE);
                commentRepo.save(comment);
            }
            artwork.setCommentCount(commentCount);
            artworkRepo.save(artwork);
        }
        System.out.println("💬 Seeded comments");
    }

    // ================= HELPERS =================
    private OffsetDateTime randomPastDate(int maxDaysAgo) {
        return OffsetDateTime.now()
                .minusDays(random.nextInt(maxDaysAgo) + 1)
                .minusHours(random.nextInt(24))
                .minusMinutes(random.nextInt(60));
    }

    private <T extends Enum<T>> T randomEnum(Class<T> clazz) {
        T[] values = clazz.getEnumConstants();
        return values[random.nextInt(values.length)];
    }
}