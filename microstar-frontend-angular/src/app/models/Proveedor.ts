export class Proveedor {
  idProveedor: number = 0;
  ruc: string = '';
  razonSocial: string = '';
}

export class ConsultaRuc {
  disponible: boolean = false;
  ruc: string = '';
  razonSocial: string | null = null;
  mensaje: string = '';
}
