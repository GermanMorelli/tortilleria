/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidoDomicilio;

import com.mycompany.tortilleriadtos.PedidoDTO;

/**
 *
 * @author USUARIO
 */
public class FachadaNegocio {

    private GestorPedido control = new GestorPedido();

    public void registrarPedido(PedidoDTO pedido) {

        control.registrarPedido(pedido);
    }
}