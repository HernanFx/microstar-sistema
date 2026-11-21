export class Movimiento {
  idMovimiento: number = 0;
  tipo: string = '';
  idProducto: number = 0;
  producto: string = '';
  cantidad: number = 0;
  stockResultante: number = 0;
  usuario: string = '';
  proveedor: string | null = null;
  motivo: string | null = null;
  numeroVenta: string | null = null;
  fecha: string = '';
}
