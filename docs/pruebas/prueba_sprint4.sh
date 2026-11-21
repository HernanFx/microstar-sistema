#!/usr/bin/env bash
# Pruebas del Sprint 4. Requiere tres instancias del backend:
#   8083 modo pruebas (bdmicrostar)
#   8084 seguridad activa y API de RUC inalcanzable (--app.ruc.url=http://localhost:9/ruc --app.ruc.token=prueba)
#   8085 modo pruebas sobre la base de carga bdmicrostar_carga
A=${API_PRUEBAS:-http://localhost:8083}/api
S=${API_SEGURA:-http://localhost:8084}/api
C=${API_CARGA:-http://localhost:8085}/api
PSQL="/c/Program Files/PostgreSQL/18/bin/psql.exe"
export PGPASSWORD=${DB_PASSWORD:-1234}
J='Content-Type: application/json'
for u in $A $S $C; do curl -s --retry 30 --retry-connrefused --retry-delay 2 -o /dev/null $u/auth/login; done
cod() { curl -s -o /dev/null -w "%{http_code}" "$@"; }
campo() { python -c "import sys,json;d=json.load(sys.stdin);print($1)"; }
token() { curl -s -H "$J" -d "{\"nombreUsuario\":\"$1\",\"contrasena\":\"123456\"}" $S/auth/login | campo 'd["token"]'; }

SUF=$(date +%H%M%S)
IDP=$(curl -s $A/proveedores | campo 'd[0]["idProveedor"]')
nuevo() { curl -s -H "$J" -d "{\"codigo\":\"$1\",\"nombre\":\"Producto sprint 4 $1\",\"precio\":$2,\"stockMinimo\":2}" $A/productos | campo 'd["idProducto"]'; }
ajustar() { curl -s -o /dev/null -H "$J" -d "{\"idProducto\":$1,\"cantidadContada\":$2,\"motivo\":\"preparar prueba\"}" $A/movimientos/ajuste; }
en_stock_bajo() { curl -s $A/reportes/stock-bajo | campo "any(p['idProducto']==$1 for p in d)"; }

echo "== HU-10 Productos con stock bajo (CP-10): stock mínimo 2"
ID=$(nuevo "S4A-$SUF" 30.00)
for st in 3 2 1; do ajustar $ID $st; echo "stock $st -> aparece en el reporte: $(en_stock_bajo $ID)"; done
TA=$(token almacenero); TV=$(token vendedor)
echo "almacenero consulta el stock bajo: $(cod -H "Authorization: Bearer $TA" $S/reportes/stock-bajo)"
echo "vendedor consulta el stock bajo: $(cod -H "Authorization: Bearer $TV" $S/reportes/stock-bajo)"

echo "== HU-20 Anular una venta (CP-20)"
ID2=$(nuevo "S4B-$SUF" 40.00)
curl -s -o /dev/null -H "$J" -d "{\"idProducto\":$ID2,\"idProveedor\":$IDP,\"cantidad\":5}" $A/movimientos/entrada
V=$(curl -s -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID2,\"cantidad\":2}]}" $A/ventas | campo 'd["idVenta"]')
echo "stock después de vender 2: $(curl -s $A/productos/$ID2 | campo 'd["stock"]')"
echo "anular sin motivo: $(cod -X PATCH -H "$J" -d '{"motivo":""}' $A/ventas/$V/anular)"
echo "vendedor anula: $(cod -X PATCH -H "Authorization: Bearer $TV" -H "$J" -d '{"motivo":"error"}' $S/ventas/$V/anular)"
curl -s -X PATCH -H "$J" -d '{"motivo":"error de registro"}' $A/ventas/$V/anular | campo 'd["numeroVenta"], "| estado", d["estado"], "| motivo", d["motivoAnulacion"]'
echo "stock restituido: $(curl -s $A/productos/$ID2 | campo 'd["stock"]')"
curl -s $A/movimientos/kardex/$ID2 | campo '"último movimiento del kardex:", d[0]["tipo"], d[0]["cantidad"], "-> stock", d[0]["stockResultante"]'
curl -s -X PATCH -H "$J" -d '{"motivo":"otra vez"}' $A/ventas/$V/anular | campo '"segundo intento:", d["status"], "|", d["mensaje"]'

echo "== HU-26 Reporte de ventas por periodo (CP-26)"
HOY=$(date +%F)
ANTES=$(curl -s "$A/reportes/ventas?desde=$HOY&hasta=$HOY" | campo 'd["cantidadVentas"], d["montoTotal"], d["ventasAnuladas"]')
curl -s -o /dev/null -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID2,\"cantidad\":1}]}" $A/ventas
V2=$(curl -s -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID2,\"cantidad\":1}]}" $A/ventas | campo 'd["idVenta"]')
curl -s -o /dev/null -X PATCH -H "$J" -d '{"motivo":"prueba del reporte"}' $A/ventas/$V2/anular
DESPUES=$(curl -s "$A/reportes/ventas?desde=$HOY&hasta=$HOY" | campo 'd["cantidadVentas"], d["montoTotal"], d["ventasAnuladas"]')
echo "antes (ventas, monto, anuladas): $ANTES"
echo "después de 1 venta de S/ 40 y 1 venta anulada: $DESPUES"
curl -s "$A/reportes/ventas?desde=$HOY&hasta=$HOY" | campo '"por vendedor:", [(v["vendedor"], v["cantidadVentas"], v["montoTotal"]) for v in d["porVendedor"]]'
curl -s "$A/reportes/ventas?desde=2026-12-31&hasta=2026-01-01" | campo '"fecha inicial posterior a la final:", d["status"], "|", d["mensaje"]'
echo "vendedor obtiene el reporte: $(cod -H "Authorization: Bearer $TV" $S/reportes/ventas)"

echo "== RNF-01 Tiempos de respuesta (CP-28)"
ID3=$(nuevo "S4C-$SUF" 10.00)
curl -s -o /dev/null -H "$J" -d "{\"idProducto\":$ID3,\"idProveedor\":$IDP,\"cantidad\":50}" $A/movimientos/entrada
curl -s -o /dev/null $A/productos
for i in $(seq 10); do curl -s -o /dev/null -w "%{time_total}\n" "$A/productos?buscar=PRD"; done | sort -n | tail -1 | xargs echo "consulta de productos, peor de 10 (s):"
T=$(for i in $(seq 10); do curl -s -o /dev/null -w "%{time_total} %{http_code}\n" -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID3,\"cantidad\":1}]}" $A/ventas; done | sort -n)
echo "registro de venta, peor de 10 (s): $(echo "$T" | tail -1 | cut -d' ' -f1) | registradas con 201: $(echo "$T" | grep -c ' 201') de 10"

echo "== RNF-04 Falla de la API externa (CP-31), instancia 8084 sin servicio de RUC"
TAD=$(token admin)
curl -s -w " | %{time_total} s" -H "Authorization: Bearer $TAD" $S/proveedores/ruc/20428702426 | python -c "import sys;t=sys.stdin.read();b,s=t.rsplit(' | ',1);import json;d=json.loads(b);print('consulta de RUC:', 'disponible', d['disponible'], '|', d['mensaje'], '|', s)"
RUC="20$(date +%d%H%M%S)$((RANDOM%10))"
echo "registro manual del proveedor: $(cod -H "Authorization: Bearer $TAD" -H "$J" -d "{\"ruc\":\"$RUC\",\"razonSocial\":\"Proveedor manual $SUF\"}" $S/proveedores)"
echo "listado de productos durante la falla: $(cod -H "Authorization: Bearer $TAD" $S/productos)"

echo "== RNF-05 Capacidad prevista (CP-32), base bdmicrostar_carga"
"$PSQL" -q -U postgres -h localhost -d bdmicrostar_carga -c "
insert into productos (codigo, nombre, precio, stock, stock_minimo)
select 'CAR-' || lpad(g::text, 5, '0'), 'Producto de carga ' || g, 10 + (g % 90), 20, 5
from generate_series(1, 5000) g on conflict do nothing;
insert into usuarios (activo, contrasena_hash, nombre_completo, nombre_usuario, id_rol)
select true, (select contrasena_hash from usuarios where nombre_usuario = 'vendedor'), 'Usuario de carga ' || g, 'carga' || lpad(g::text, 2, '0'),
       (select id_rol from usuarios where nombre_usuario = 'vendedor')
from generate_series(1, 20) g on conflict do nothing;"
"$PSQL" -U postgres -h localhost -d bdmicrostar_carga -tAc "select 'registrados: ' || (select count(*) from productos) || ' productos y ' || (select count(*) from usuarios) || ' usuarios'"
curl -s -o /dev/null $C/productos
curl -s -w "%{time_total}" -o /dev/null $C/productos | xargs echo "listado completo de productos (s):"
curl -s $C/productos | campo '"productos devueltos:", len(d)'
curl -s -w "%{time_total}" -o /dev/null "$C/productos?buscar=CAR-04999" | xargs echo "búsqueda entre 5000 productos (s):"
echo "venta con 20 usuarios y 5000 productos: $(cod -H "$J" -d '{"detalles":[{"idProducto":10,"cantidad":1}]}' $C/ventas)"
