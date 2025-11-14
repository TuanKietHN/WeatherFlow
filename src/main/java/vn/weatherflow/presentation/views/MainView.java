package vn.weatherflow.presentation.views;

import com.google.inject.Inject;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import io.github.palexdev.materialfx.controls.MFXToggleButton;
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

    // UI Components
    private HeaderView headerView;
    private WeatherDashboardView dashboardView;
    private SidebarView sidebarView;
    private VBox loadingView;

    @Inject
    public MainView(WeatherService weatherService,
                    GeoLocationService geoLocationService,
                    ThemeService themeService,
                    AnimationService animationService,
                    NotificationService notificationService,
                    ThemeManager themeManager,
                    SettingsRepository settingsRepository) {

        this.weatherService = weatherService;
        this.geoLocationService = geoLocationService;
        this.themeService = themeService;
        this.animationService = animationService;
        this.notificationService = notificationService;
        this.themeManager = themeManager;
        this.settingsRepository = settingsRepository;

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

        headerView = new HeaderView(themeManager);
        dashboardView = new WeatherDashboardView(weatherService, animationService);
        sidebarView = new SidebarView(geoLocationService, themeService, settingsRepository);

        mainContainer.setTop(headerView.getView());
        mainContainer.setCenter(dashboardView.getView());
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
                                "Không thể xác định vị trí hiện tại. Đang sử dụng Hà Nội làm mặc định."
                        );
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

        public HeaderView(ThemeManager themeManager) {
            view = new HBox(20);
            view.setPadding(new Insets(15));
            view.setAlignment(Pos.CENTER_LEFT);
            view.getStyleClass().add("header-view");

            Text title = new Text("WeatherFlow");
            title.getStyleClass().add("app-title");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            MFXButton refreshButton = new MFXButton("Refresh");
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
    }

    // ===========================================================================================
    // WEATHER DASHBOARD VIEW
    // ===========================================================================================

    private static class WeatherDashboardView {

        private final VBox view;
        private final WeatherService weatherService;
        private final AnimationService animationService;

        private LocationData currentLocation;

        private final Text locationText = new Text();
        private final Text tempText = new Text();
        private final Text descText = new Text();

        private final HBox currentBox = new HBox(20);
        private final VBox hourlyBox = new VBox(8);
        private final VBox dailyBox = new VBox(8);

        public WeatherDashboardView(WeatherService weatherService, AnimationService animationService) {
            this.weatherService = weatherService;
            this.animationService = animationService;

            view = new VBox(20);
            view.setPadding(new Insets(20));
            view.getStyleClass().add("dashboard-view");

            locationText.getStyleClass().add("location-text");
            tempText.getStyleClass().add("temp-text");
            descText.getStyleClass().add("desc-text");

            currentBox.getChildren().addAll(tempText, descText);

            hourlyBox.getStyleClass().add("hourly-box");
            dailyBox.getStyleClass().add("daily-box");

            view.getChildren().addAll(locationText, currentBox, hourlyBox, dailyBox);
        }

        public void updateLocation(LocationData loc) {
            log.info("Updating dashboard for location: {}", loc.getDisplayName());
            this.currentLocation = loc;
            locationText.setText(loc.getDisplayName());

            fetchCurrentWeather(loc);
            fetchForecast(loc);
        }

        public Single<Boolean> refreshData() {
            log.info("Refreshing dashboard data");
            if (currentLocation != null) {
                fetchCurrentWeather(currentLocation);
                fetchForecast(currentLocation);
            }
            return Single.just(true);
        }

        private void fetchCurrentWeather(LocationData loc) {
            weatherService.getCurrentWeather(loc)
                    .subscribe(data -> {
                        tempText.setText(String.format("%.1f°", data.getTemperature()));
                        descText.setText(data.getDescription());
                        animationService.fadeIn(currentBox, 250);
                    }, err -> {
                        log.error("Failed to load current weather", err);
                        tempText.setText("N/A");
                        descText.setText("Không thể tải thời tiết");
                        animationService.fadeIn(currentBox, 250);
                    });
        }

        private void fetchForecast(LocationData loc) {
            weatherService.getForecast(loc, 7)
                    .subscribe(fc -> {
                        hourlyBox.getChildren().clear();
                        dailyBox.getChildren().clear();

                        Text hTitle = new Text("Giờ tới");
                        hTitle.getStyleClass().add("section-title");
                        Text dTitle = new Text("Ngày tới");
                        dTitle.getStyleClass().add("section-title");

                        hourlyBox.getChildren().addAll(hTitle, new Text("(Đang cập nhật dữ liệu dự báo...)"));
                        dailyBox.getChildren().addAll(dTitle, new Text("(Đang cập nhật dữ liệu dự báo...)"));
                    }, err -> {
                        log.error("Failed to load forecast", err);
                        hourlyBox.getChildren().clear();
                        dailyBox.getChildren().clear();

                        hourlyBox.getChildren().add(new Text("Không thể tải dự báo giờ"));
                        dailyBox.getChildren().add(new Text("Không thể tải dự báo ngày"));
                    });
        }

        public VBox getView() {
            return view;
        }
    }

    // ===========================================================================================
    // SIDEBAR VIEW (MaterialFX)
    // ===========================================================================================

    private static class SidebarView {
        private final VBox view;
        private final ObjectProperty<LocationData> selectedLocation = new SimpleObjectProperty<>();

        public SidebarView(GeoLocationService geoLocationService,
                           ThemeService themeService,
                           SettingsRepository settingsRepository) {

            view = new VBox(12);
            view.setPadding(new Insets(20));
            view.setPrefWidth(300);
            view.getStyleClass().add("sidebar-view");

            // Toggle: dùng thủ đô khi không cấp quyền
            MFXToggleButton toggle = new MFXToggleButton("Dùng thủ đô khi không cấp quyền");
            boolean init = settingsRepository.getBooleanSetting("use_capital_when_no_permission", true);
            toggle.setSelected(init);
            toggle.selectedProperty().addListener((obs, oldV, newV) ->
                    settingsRepository.setSetting("use_capital_when_no_permission", String.valueOf(newV))
            );

            // Search field
            MFXTextField searchField = new MFXTextField();
            searchField.setPromptText("Nhập tên thành phố...");

            // Buttons
            HBox buttonRow = new HBox(10);
            MFXButton searchBtn = new MFXButton("Tìm");
            MFXButton favBtn = new MFXButton("Thêm yêu thích");
            buttonRow.getChildren().addAll(searchBtn, favBtn);

            searchBtn.setOnAction(e -> {
                String q = searchField.getText();
                if (q != null && !q.isBlank()) {
                    geoLocationService.searchLocation(q)
                            .subscribe(loc -> selectedLocation.set(loc), err -> {
                                log.error("Failed to search location: {}", q, err);
                            });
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

            view.getChildren().addAll(toggle, searchField, buttonRow);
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
