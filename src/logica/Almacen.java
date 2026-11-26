package logica;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import modelo.Pedido;
import modelo.Producto;

public class Almacen {

    private static final String FIRMA_CATALOGO = "RESTAURANTE-CATALOGO-v1";
    private static final String FIRMA_PEDIDOS = "RESTAURANTE-PEDIDOS-v1";

    private File archivoCatalogo;
    private File archivoPedidos;

    public Almacen(File carpeta) {
        archivoCatalogo = new File(carpeta, "catalogo.dat");
        archivoPedidos = new File(carpeta, "pedidos.dat");
    }

    public File getArchivoCatalogo() {
        return archivoCatalogo;
    }

    public File getArchivoPedidos() {
        return archivoPedidos;
    }

    public void guardarCatalogo(ArrayList<Producto> productos) throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivoCatalogo))) {
            salida.writeUTF(FIRMA_CATALOGO);
            salida.writeInt(productos.size());
            for (int i = 0; i < productos.size(); i++) {
                salida.writeObject(productos.get(i));
            }
        }
    }

    public void guardarPedidos(ArrayList<Pedido> pedidos) throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivoPedidos))) {
            salida.writeUTF(FIRMA_PEDIDOS);
            salida.writeInt(pedidos.size());
            for (int i = 0; i < pedidos.size(); i++) {
                salida.writeObject(pedidos.get(i));
            }
        }
    }

    public ArrayList<Producto> cargarCatalogo() throws IOException {
        ArrayList<Producto> lista = new ArrayList<Producto>();
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivoCatalogo))) {
            revisarFirma(entrada, FIRMA_CATALOGO, archivoCatalogo);
            int cantidad = entrada.readInt();
            for (int i = 0; i < cantidad; i++) {
                lista.add((Producto) entrada.readObject());
            }
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("El archivo " + archivoCatalogo.getName() + " tiene datos que no se reconocen.");
        }
        return lista;
    }

    public ArrayList<Pedido> cargarPedidos() throws IOException {
        ArrayList<Pedido> lista = new ArrayList<Pedido>();
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivoPedidos))) {
            revisarFirma(entrada, FIRMA_PEDIDOS, archivoPedidos);
            int cantidad = entrada.readInt();
            for (int i = 0; i < cantidad; i++) {
                lista.add((Pedido) entrada.readObject());
            }
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("El archivo " + archivoPedidos.getName() + " tiene datos que no se reconocen.");
        }
        return lista;
    }

    private void revisarFirma(ObjectInputStream entrada, String esperada, File archivo) throws IOException {
        String firma = entrada.readUTF();
        if (!firma.equals(esperada)) {
            throw new IOException("El archivo " + archivo.getName() + " no es del tipo esperado.");
        }
    }
}
