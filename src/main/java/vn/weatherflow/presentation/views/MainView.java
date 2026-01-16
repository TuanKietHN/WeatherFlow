package vn.weatherflow.presentation.views;

import com.google.inject.Inject;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import io.reactivex.rxjava3.core.Single;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import lombok.extern.slf4j.Slf4j;
import vn.weatherflow.core.theme.ThemeManager;
import vn.weatherflow.data.database.SettingsRepository;
import vn.weatherflow.data.models.LocationData;
import vn.weatherflow.service.animation.AnimationService;
import vn.weatherflow.service.geolocation.GeoLocationService;
import vn.weatherflow.service.notification.NotificationService;
import vn.weatherflow.service.theme.ThemeService;
import vn.weatherflow.service.weather.WeatherService;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import vn.weatherflow.core.config.AppConfig;
import vn.weatherflow.service.language.LanguageService;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;

@Slf4j
public class MainView {

    private final StackPane root;
    private final BorderPane mainContainer;

    // Services
    private final WeatherService weatherService;
    private final GeoLocationService geoLocationService;
    private final ThemeService themeService;
    private final AnimationService animationService;
    private final NotificationService notificationService;
    private final ThemeManager themeManager;
    private final SettingsRepository settingsRepository;
    private final LanguageService languageService;

    // UI Components
    private HeaderView headerView;
    private vn.weatherflow.presentation.views.WeatherDashboardView dashboardView;
    private SidebarView sidebarView;
    private VBox loadingView;

    @Inject
    public MainView(WeatherService weatherService,
            GeoLocationService geoLocationService,
            ThemeService themeService,
            AnimationService animationService,
            NotificationService notificationService,
            ThemeManager themeManager,
            SettingsRepository settingsRepository,
            LanguageService languageService) {

        this.weatherService = weatherService;
        this.geoLocationService = geoLocationService;
        this.themeService = themeService;
        this.animationService = animationService;
        this.notificationService = notificationService;
        this.themeManager = themeManager;
        this.settingsRepository = settingsRepository;
        this.languageService = languageService;

        this.root = new StackPane();
        this.mainContainer = new BorderPane();

        initializeView();
        setupEventHandlers();
        loadInitialData();
    }

    // ===========================================================================================
    // INIT VIEW
    // ===========================================================================================

    private void initializeView() {
        log.info("Initializing main view...");

        createLoadingView();

        headerView = new HeaderView(themeManager, languageService);
        dashboardView = new vn.weatherflow.presentation.views.WeatherDashboardView(weatherService, animationService,
                languageService);
        sidebarView = new SidebarView(geoLocationService, themeService, settingsRepository, weatherService,
                animationService, languageService, headerView, dashboardView);

        // Wrap dashboard in ScrollPane for scrolling
        ScrollPane dashboardScroll = new ScrollPane(dashboardView.getView());
        dashboardScroll.setFitToWidth(true);
        dashboardScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        dashboardScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        dashboardScroll.getStyleClass().add("dashboard-scroll");

        mainContainer.setTop(headerView.getView());
        mainContainer.setCenter(dashboardScroll);
        mainContainer.setLeft(sidebarView.getView());

        mainContainer.getStyleClass().add("main-container");
        mainContainer.setPadding(new Insets(0));

        root.getChildren().add(mainContainer);
        root.getStyleClass().add("main-view");

        log.info("Main view initialized successfully");
    }

    private void createLoadingView() {
        loadingView = new VBox(20);
        loadingView.setAlignment(Pos.CENTER);
        loadingView.getStyleClass().add("loading-view");

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(100, 100);

        Text loadingText = new Text("Loading WeatherFlow...");
        loadingText.getStyleClass().add("loading-text");

        loadingView.getChildren().addAll(spinner, loadingText);
    }

    // ===========================================================================================
    // EVENT HANDLERS & DATA LOADING
    // ===========================================================================================

    private void setupEventHandlers() {
        // Theme changes
        themeService.themeProperty().subscribe(newTheme -> {
            log.info("Theme changed to {}", newTheme);
            if (root.getScene() != null) {
                themeManager.applyTheme(root.getScene());
            }
        });

        // Location changes
        sidebarView.selectedLocationProperty().addListener((obs, oldLoc, newLoc) -> {
            if (newLoc != null) {
                log.info("Location changed to: {}", newLoc.getDisplayName());
                dashboardView.updateLocation(newLoc);
            }
        });

        // Refresh request
        headerView.refreshRequestedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                log.info("Refresh requested");
                refreshWeatherData();
                headerView.refreshRequestedProperty().set(false);
            }
        });
    }

    private void loadInitialData() {
        log.info("Loading initial data...");
        showLoading();

        geoLocationService.getCurrentLocation()
                .subscribe(loc -> {
                    log.info("Current location determined: {}", loc.getDisplayName());
                    Platform.runLater(() -> {
                        sidebarView.setCurrentLocation(loc);
                        dashboardView.updateLocation(loc);
                        hideLoading();
                    });
                }, err -> {
                    log.error("Failed to get current location, using fallback", err);
                    Platform.runLater(() -> {
                        LocationData fallback = LocationData.builder()
                                .cityName("Hanoi")
                                .country("Vietnam")
                                .countryCode("VN")
                                .latitude(21.0285)
                                .longitude(105.8542)
                                .timezone("Asia/Ho_Chi_Minh")
                                .build();

                        sidebarView.setCurrentLocation(fallback);
                        dashboardView.updateLocation(fallback);
                        hideLoading();

                        notificationService.showWarning(
                                "Location Services",
                                "Không thể xác định vị trí hiện tại. Đang sử dụng Hà Nội làm mặc định.");
                    });
                });
    }

    private void refreshWeatherData() {
        log.info("Refreshing weather data...");
        showLoading();

        dashboardView.refreshData()
                .subscribe(ok -> {
                    Platform.runLater(this::hideLoading);
                    notificationService.showInfo("Refresh Complete", "Cập nhật dữ liệu thời tiết thành công.");
                }, err -> {
                    log.error("Failed to refresh weather data", err);
                    Platform.runLater(this::hideLoading);
                    notificationService.showError("Refresh Failed", "Không thể cập nhật dữ liệu thời tiết.");
                });
    }

    private void showLoading() {
        if (!root.getChildren().contains(loadingView)) {
            root.getChildren().add(loadingView);
            animationService.fadeIn(loadingView, 300);
        }
    }

    private void hideLoading() {
        if (root.getChildren().contains(loadingView)) {
            animationService.fadeOut(loadingView, 300, () -> root.getChildren().remove(loadingView));
        }
    }

    public StackPane getView() {
        return root;
    }

    // ===========================================================================================
    // HEADER VIEW (MaterialFX)
    // ===========================================================================================

    private static class HeaderView {
        private final HBox view;
        private final BooleanProperty refreshRequested = new SimpleBooleanProperty(false);
        private final LanguageService languageService;

        public HeaderView(ThemeManager themeManager, LanguageService languageService) {
            this.languageService = languageService;
            view = new HBox(20);
            view.setPadding(new Insets(15));
            view.setAlignment(Pos.CENTER_LEFT);
            view.getStyleClass().add("header-view");

            Text title = new Text("WeatherFlow");
            title.getStyleClass().add("app-title");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            MFXButton refreshButton = new MFXButton(languageService.tr("refresh"));
            refreshButton.getStyleClass().add("refresh-button");
            refreshButton.setOnAction(e -> refreshRequested.set(true));

            view.getChildren().addAll(title, spacer, refreshButton);
        }

        public HBox getView() {
            return view;
        }

        public BooleanProperty refreshRequestedProperty() {
            return refreshRequested;
        }

        public void updateLabels() {
            ((MFXButton) view.getChildren().get(2)).setText(languageService.tr("refresh"));
        }
    }

    // ===========================================================================================
    // SIDEBAR VIEW (MaterialFX)
    // ===========================================================================================

    private static class SidebarView {
        private final VBox view;
        private final ObjectProperty<LocationData> selectedLocation = new SimpleObjectProperty<>();
        private final ListView<LocationData> favoritesList = new ListView<>();
        private final AnimationService animationService;
        private final LanguageService languageService;
        private final HeaderView headerView;
        private final vn.weatherflow.presentation.views.WeatherDashboardView dashboardView;

        public SidebarView(GeoLocationService geoLocationService,
                ThemeService themeService,
                SettingsRepository settingsRepository,
                WeatherService weatherService,
                AnimationService animationService,
                LanguageService languageService,
                HeaderView headerView,
                vn.weatherflow.presentation.views.WeatherDashboardView dashboardView) {
            this.animationService = animationService;
            this.languageService = languageService;
            this.headerView = headerView;
            this.dashboardView = dashboardView;

            view = new VBox(12);
            view.setPadding(new Insets(20));
            view.setPrefWidth(300);
            view.getStyleClass().add("sidebar-view");

            // Search field
            MFXTextField searchField = new MFXTextField();
            searchField.setPromptText("Nhập tên thành phố...");

            // Buttons
            HBox buttonRow = new HBox(10);
            MFXButton searchBtn = new MFXButton("Tìm");
            MFXButton favBtn = new MFXButton("Thêm yêu thích");
            buttonRow.getChildren().addAll(searchBtn, favBtn);

            HBox langRow = new HBox(8);
            MFXButton viBtn = new MFXButton("VI");
            MFXButton enBtn = new MFXButton("EN");
            viBtn.setOnAction(e -> {
                languageService.setLanguage("vi");
                headerView.updateLabels();
                dashboardView.refreshData();
            });
            enBtn.setOnAction(e -> {
                languageService.setLanguage("en");
                headerView.updateLabels();
                dashboardView.refreshData();
            });
            langRow.getChildren().addAll(viBtn, enBtn);

            ListView<LocationData> searchResultsList = new ListView<>();
            searchResultsList.setPrefHeight(150);

            searchBtn.setOnAction(e -> {
                String q = searchField.getText();
                if (q != null && !q.isBlank()) {
                    geoLocationService.searchLocations(q, 5)
                            .subscribe(list -> {
                                searchResultsList.getItems().setAll(list);
                            }, err -> {
                                log.error("Failed to search locations: {}", q, err);
                            });
                }
            });
            searchResultsList.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(LocationData item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        Button select = new Button(languageService.tr("select"));
                        select.setOnAction(e -> selectedLocation.set(item));
                        HBox box = new HBox(8, new Text(item.getDisplayName()), select);
                        setGraphic(box);
                    }
                }
            });

            favBtn.setOnAction(e -> {
                LocationData loc = selectedLocation.get();
                if (loc != null) {
                    geoLocationService.saveFavoriteLocation(loc)
                            .subscribe(v -> log.info("Saved favorite location: {}", loc.getDisplayName()),
                                    er -> log.error("Failed to save favorite location", er));
                }
            });

            view.getChildren().addAll(searchField, buttonRow, langRow, searchResultsList);

            VBox capitalsBox = new VBox(8);
            Text capitalsTitle = new Text(languageService.tr("capitals_title"));
            capitalsTitle.getStyleClass().add("section-title");
            capitalsBox.getChildren().add(capitalsTitle);
            view.getChildren().add(capitalsBox);

            java.util.Map<String, double[]> capitalCoords = new java.util.LinkedHashMap<>();
            capitalCoords.put("Washington, US", new double[] { 38.9072, -77.0369 });
            capitalCoords.put("Beijing, CN", new double[] { 39.9042, 116.4074 });
            capitalCoords.put("Tokyo, JP", new double[] { 35.6762, 139.6503 });
            capitalCoords.put("London, GB", new double[] { 51.5074, -0.1278 });
            capitalCoords.put("Ottawa, CA", new double[] { 45.4215, -75.6972 });
            capitalCoords.forEach((name, latlon) -> {
                HBox card = new HBox(10);
                card.getStyleClass().add("capital-card");
                Text cityText = new Text(name);
                Text valText = new Text("...");
                card.getChildren().addAll(cityText, valText);
                capitalsBox.getChildren().add(card);
                weatherService.getCurrentWeather(latlon[0], latlon[1])
                        .subscribe(data -> {
                            valText.setText(String.format("%.1f° • %s", data.getTemperature(), data.getDescription()));
                            this.animationService.fadeIn(card, 200);
                        }, err -> {
                            valText.setText("N/A");
                        });
            });

            favoritesList.setPrefHeight(200);
            view.getChildren().add(favoritesList);
            geoLocationService.getFavoriteLocations().subscribe(list -> {
                favoritesList.getItems().setAll(list);
            }, err -> {
            });
            favoritesList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
                if (newV != null) {
                    selectedLocation.set(newV);
                }
            });
        }

        public void setCurrentLocation(LocationData loc) {
            selectedLocation.set(loc);
        }

        public VBox getView() {
            return view;
        }

        public ObjectProperty<LocationData> selectedLocationProperty() {
            return selectedLocation;
        }
    }
}