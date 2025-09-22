package views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import controllers.EventListController;

public class RemoveEvent extends JFrame {
    private JTable eventsTable;
    private DefaultTableModel tableModel;
    private JButton cancelButton;
    private JButton removeButton;
    private JButton selectAllButton;
    private EventListController controller;
    
    // Columnas de la tabla
    private final String[] columnNames = {
        "Date", "Description", "Frequency", "E-mail", "Alarm", "Boolean"
    };
    
    public RemoveEvent() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setFrameProperties();
        loadSampleData(); // Cargar datos de ejemplo
    }
    
    private void initializeComponents() {
        // Inicializar el modelo de tabla
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // Definir tipos de columnas para mejor renderizado
                switch (columnIndex) {
                    case 4: // Alarm column
                    case 5: // Boolean column
                        return Boolean.class;
                    default:
                        return String.class;
                }
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                // Solo las columnas Boolean y Alarm son editables (checkboxes)
                return column == 4 || column == 5;
            }
        };
        
        // Crear la tabla
        eventsTable = new JTable(tableModel);
        eventsTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        eventsTable.getTableHeader().setReorderingAllowed(false);
        
        // Configurar ancho de columnas
        eventsTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Date
        eventsTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Description
        eventsTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Frequency
        eventsTable.getColumnModel().getColumn(3).setPreferredWidth(150); // E-mail
        eventsTable.getColumnModel().getColumn(4).setPreferredWidth(60);  // Alarm
        eventsTable.getColumnModel().getColumn(5).setPreferredWidth(60);  // Boolean
        
        // Botones
        cancelButton = new JButton("Cancel");
        removeButton = new JButton("Remover");
        selectAllButton = new JButton("Seleccionar Todos");
        
        // Asegurar que los botones sean visibles
        cancelButton.setVisible(true);
        removeButton.setVisible(true);
        selectAllButton.setVisible(true);
        
        // Inicializar controlador
        controller = new EventListController();
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Panel principal con la tabla
        JScrollPane scrollPane = new JScrollPane(eventsTable);
        scrollPane.setPreferredSize(new Dimension(600, 300));
        
        // Panel inferior con botones
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel para el botón "Seleccionar Todos" (izquierda)
        JPanel leftButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftButtonPanel.add(selectAllButton);
        
        // Panel para botones Cancel y Remover (derecha)
        JPanel rightButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightButtonPanel.add(cancelButton);
        rightButtonPanel.add(removeButton);
        
        // Agregar padding entre botones
        cancelButton.setPreferredSize(new Dimension(80, 30));
        removeButton.setPreferredSize(new Dimension(80, 30));
        
        bottomPanel.add(leftButtonPanel, BorderLayout.WEST);
        bottomPanel.add(rightButtonPanel, BorderLayout.EAST);
        
        // Agregar componentes al frame principal
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        // Manejador para el botón "Seleccionar Todos"
        selectAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectAllEvents();
            }
        });
        
        // Manejador para el botón "Remover"
        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeSelectedEvents();
            }
        });
        
        // Manejador para el botón "Cancel"
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelOperation();
            }
        });
        
        // Listener para cambios en la selección de la tabla
        eventsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonStates();
            }
        });
    }
    
    private void selectAllEvents() {
        eventsTable.selectAll();
        updateButtonStates();
    }
    
    private void removeSelectedEvents() {
        int[] selectedRows = eventsTable.getSelectedRows();
        
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, 
                "Por favor seleccione al menos un evento para eliminar.", 
                "Ningún evento seleccionado", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Confirmar eliminación
        String message;
        if (selectedRows.length == 1) {
            message = "¿Está seguro de que desea eliminar este evento?";
        } else {
            message = "¿Está seguro de que desea eliminar " + selectedRows.length + " eventos?";
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            message + "\nEsta acción no se puede deshacer.",
            "Confirmar Eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Eliminar filas desde el final hacia el principio para evitar problemas de índices
                for (int i = selectedRows.length - 1; i >= 0; i--) {
                    int row = selectedRows[i];
                    
                    // Aquí puedes obtener los datos del evento antes de eliminarlo
                    String date = (String) tableModel.getValueAt(row, 0);
                    String description = (String) tableModel.getValueAt(row, 1);
                    
                    // Llamar al controlador para eliminar del modelo/base de datos
                    // controller.removeEvent(date, description);
                    
                    // Eliminar de la tabla
                    tableModel.removeRow(row);
                }
                
                JOptionPane.showMessageDialog(this,
                    selectedRows.length + " evento(s) eliminado(s) exitosamente.",
                    "Eliminación Exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
                
                updateButtonStates();
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Error al eliminar eventos: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void cancelOperation() {
        dispose();
    }
    
    private void updateButtonStates() {
        int selectedCount = eventsTable.getSelectedRowCount();
        int totalCount = tableModel.getRowCount();
        
        removeButton.setEnabled(selectedCount > 0);
        
        // Cambiar texto del botón según el estado de selección
        if (selectedCount == totalCount && totalCount > 0) {
            selectAllButton.setText("Deseleccionar Todos");
        } else {
            selectAllButton.setText("Seleccionar Todos");
        }
    }
    
    private void setFrameProperties() {
        setTitle("Remover Eventos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Estado inicial de botones
        updateButtonStates();
        
        // Asegurar que la ventana se dimensione correctamente
        pack();
        setMinimumSize(new Dimension(650, 400));
        
        // Debug - verificar que los botones existan
        System.out.println("Cancel button: " + (cancelButton != null));
        System.out.println("Remove button: " + (removeButton != null));
        System.out.println("Select All button: " + (selectAllButton != null));
    }
    
    // Método para cargar datos de ejemplo (similar a tu captura)
    private void loadSampleData() {
        // Datos de ejemplo basados en tu captura de pantalla
        Object[][] sampleData = {
            {"04/23/2024", "Cumpleaños de un amigo", "diario", "gianny.romero@gmail.com", false, true},
            {"04/23/2024", "Cumpleaños de un amigo", "diario", "gianny.romero@gmail.com", false, true},
            {"04/23/2024", "Cumpleaños de un amigo", "diario", "gianny.romero@gmail.com", false, true},
            {"04/23/2024", "Cumpleaños de un amigo", "diario", "gianny.romero@gmail.com", false, true}
        };
        
        for (Object[] row : sampleData) {
            tableModel.addRow(row);
        }
    }
    
    // Método para agregar un nuevo evento a la tabla
    public void addEvent(String date, String description, String frequency, 
                        String email, boolean alarm, boolean enabled) {
        Object[] newRow = {date, description, frequency, email, alarm, enabled};
        tableModel.addRow(newRow);
    }
    
    // Método para limpiar todos los eventos
    public void clearAllEvents() {
        tableModel.setRowCount(0);
    }
    
    // Método para cargar eventos desde el controlador
    public void loadEventsFromController() {
        // Aquí cargarías los eventos reales desde tu controlador
        // List<Event> events = controller.getAllEvents();
        // clearAllEvents();
        // for (Event event : events) {
        //     addEvent(event.getDate(), event.getDescription(), ...);
        // }
    }
    
    // Método para mostrar la ventana
    public void showWindow() {
        setVisible(true);
    }
    
    // Método para establecer el controlador
    public void setController(EventListController controller) {
        this.controller = controller;
    }
}