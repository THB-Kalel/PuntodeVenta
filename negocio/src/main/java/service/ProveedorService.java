package service;

import mx.puntodeventa.dao.ProveedorDAO;
import mx.puntodeventa.entity.Proveedor;

import java.util.List;

public class ProveedorService {
    ProveedorDAO dao = new ProveedorDAO();


    public List<Proveedor> obtenerProveedores() throws Exception {
        return dao.listar();
    }

    public int generarID() throws Exception {
        int numeroMayor = 0;
        List<Proveedor> proveedores = dao.listar();
        for(Proveedor p: proveedores){
            if(p.getId() > numeroMayor){
                numeroMayor = p.getId();
            }
        }
        return numeroMayor + 1;
    }

    public void registrar(String nombre, String numero, String marca) throws Exception {

        if(nombre.trim().isEmpty()){
            throw new Exception("No Deje espacios vacios");

        }
        if(!numero.matches("^686\\d{7}$")){
            throw new Exception("El espacio esta vacio o no se respeta el formato");
        }
        if(marca.trim().isEmpty()){
            throw new Exception("No deje espacios vacios");
        }

        String identificador = "prov" + generarID();

        Proveedor provedor = new Proveedor();
        provedor.setIdentificador(identificador);
        provedor.setNombre(nombre);
        provedor.setContacto(numero);
        provedor.setMarca(marca);
        dao.insertar(provedor);
    }
}
