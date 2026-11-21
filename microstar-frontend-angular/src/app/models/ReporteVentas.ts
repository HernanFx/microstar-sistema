export class VentasPorVendedor {
  vendedor: string = '';
  cantidadVentas: number = 0;
  montoTotal: number = 0;
}

export class ReporteVentas {
  desde: string = '';
  hasta: string = '';
  cantidadVentas: number = 0;
  montoTotal: number = 0;
  ventasAnuladas: number = 0;
  porVendedor: VentasPorVendedor[] = [];
}
