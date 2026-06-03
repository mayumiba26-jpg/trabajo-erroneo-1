package pe.edu.upeu.syselectrotech.controller;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import pe.edu.upeu.syselectrotech.config.AppContext;
import pe.edu.upeu.syselectrotech.dto.SessionManager;
import pe.edu.upeu.syselectrotech.service.IMenuMenuItemDao;

import java.io.IOException;

public class MainGuiController {

    @FXML TabPane  tabPaneFx;
    @FXML BorderPane mainRoot;
    @FXML Label    lblModulo;
    @FXML Label    lblUsuarioTop;
    @FXML Label    lblPerfilTop;
    @FXML Button   btnModo;

    // Contenedores de notificaciones simplificados
    @FXML Button   btnNotif;
    @FXML Label    badgeNotif;
    @FXML VBox     panelNotif;
    @FXML VBox     listaNotif;

    // Sidebar únicamente con lo esencial (Como en tu modelo de manual)
    @FXML Button btnDashboard;
    @FXML Button btnProductos;
    @FXML Button btnClientes;
    @FXML Button btnVentas;
    @FXML Button btnReportes;

    private final IMenuMenuItemDao menuDao;
    private boolean modoOscuro = false;
    private Button btnActivo = null;

    public MainGuiController(IMenuMenuItemDao menuDao) {
        this.menuDao = menuDao;
    }

    @FXML
    public void initialize() {
        lblUsuarioTop.setText(SessionManager.getInstance().getUserName());
        lblPerfilTop.setText(SessionManager.getInstance().getUserPerfil());

        // Notificaciones en 0 de arranque para evitar ruido visual
        listaNotif.getChildren().clear();
        badgeNotif.setText("0");
        badgeNotif.setVisible(false);

        Platform.runLater(() -> abrirVista("/view/dashboard.fxml", "Dashboard", btnDashboard));
    }

    /* =================== NAVEGACIÓN SIMPLIFICADA =================== */

    @FXML void navDashboard(ActionEvent e) { abrirVista("/view/dashboard.fxml",    "Dashboard", btnDashboard); }
    @FXML void navProductos(ActionEvent e) { abrirVista("/view/main_producto.fxml", "Productos", btnProductos); }
    @FXML void navClientes(ActionEvent e)  { abrirVista("/view/main_cliente.fxml",  "Clientes",  btnClientes); }
    @FXML void navVentas(ActionEvent e)    { abrirVista("/view/main_venta.fxml",    "Ventas",    btnVentas); }
    @FXML void navReportes(ActionEvent e)  { abrirVista("/view/main_reporte.fxml",  "Reportes",  btnReportes); }

    private void abrirVista(String fxmlPath, String titulo, Button btnNav) {
        if (btnActivo != null) {
            btnActivo.getStyleClass().remove("sidebar-btn-active");
            if (!btnActivo.getStyleClass().contains("sidebar-btn"))
                btnActivo.getStyleClass().add("sidebar-btn");
        }
        btnActivo = btnNav;
        if (btnNav != null && !btnNav.getStyleClass().contains("sidebar-btn-active"))
            btnNav.getStyleClass().add("sidebar-btn-active");

        lblModulo.setText(titulo);

        try {
            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();

            ScrollPane sp = new ScrollPane(root);
            sp.setFitToWidth(true); sp.setFitToHeight(true);
            sp.getStyleClass().add("content-scroll");

            Tab tab = new Tab(titulo, sp);
            tab.setClosable(true);

            FadeTransition ft = new FadeTransition(Duration.millis(220), root);
            ft.setFromValue(0); ft.setToValue(1); ft.play();

            tabPaneFx.getTabs().clear();
            tabPaneFx.getTabs().add(tab);
            tabPaneFx.getSelectionModel().selectLast();

        } catch (Exception ex) {
            mostrarPlaceholder(titulo);
        }
    }

    private void mostrarPlaceholder(String titulo) {
        VBox ph = new VBox(16);
        ph.setAlignment(javafx.geometry.Pos.CENTER);
        ph.setStyle("-fx-background-color:#F1F5F9;");
        Label ico = new Label("🚧");
        ico.setStyle("-fx-font-size:52px;");
        Label msg = new Label("Módulo «" + titulo + "» en construcción");
        msg.setStyle("-fx-font-size:18px; -fx-text-fill:#64748B; -fx-font-weight:bold;");
        ph.getChildren().addAll(ico, msg);

        Tab tab = new Tab(titulo, ph);
        tab.setClosable(true);
        tabPaneFx.getTabs().clear();
        tabPaneFx.getTabs().add(tab);
    }

    /* =================== MODO OSCURO =================== */
    @FXML
    private void toggleModo(ActionEvent e) {
        modoOscuro = !modoOscuro;
        Scene scene = mainRoot.getScene();
        if (modoOscuro) {
            mainRoot.getStyleClass().add("dark-mode");
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/css/erp-theme.css").toExternalForm());
            btnModo.setText("☀ Modo Claro");
        } else {
            mainRoot.getStyleClass().remove("dark-mode");
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/css/erp-theme.css").toExternalForm());
            btnModo.setText("🌙 Modo Oscuro");
        }
    }

    /* =================== PANEL DE NOTIFICACIONES =================== */
    @FXML
    private void toggleNotificaciones(ActionEvent e) {
        boolean visible = panelNotif.isVisible();
        panelNotif.setVisible(!visible);
        panelNotif.setManaged(!visible);
    }

    /* =================== CERRAR SESIÓN =================== */
    @FXML
    private void cerrarSesion(ActionEvent e) {
        try {
            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent loginRoot = loader.load();

            Stage stage = (Stage) mainRoot.getScene().getWindow();
            Scene scene = new Scene(loginRoot);
            stage.setScene(scene);
            stage.setTitle("SysElectroTech — Iniciar Sesión");
            stage.show();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}