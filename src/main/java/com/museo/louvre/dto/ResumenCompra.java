package com.museo.louvre.dto;

import com.museo.louvre.entity.Compra;
import com.museo.louvre.entity.DetalleCompra;
import java.util.List;

public record ResumenCompra(Compra compra, List<DetalleCompra> detalles) {}