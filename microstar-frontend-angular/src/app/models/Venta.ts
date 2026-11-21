export class LineaVenta {
  idProducto: number = 0;
  codigo: string = '';
  producto: string = '';
  cantidad: number = 0;
  precioUnitario: number = 0;
  subtotal: number = 0;
}

export class Venta {
  idVenta: number = 0;
  numeroVenta: string = '';
  fecha: string = '';
  total: number = 0;
  estado: string = '';
  vendedor: string = '';
  motivoAnulacion: string | null = null;
  fechaAnulacion: string | null = null;
  detalles: LineaVenta[] = [];
}
