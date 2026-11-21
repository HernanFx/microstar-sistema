#!/usr/bin/env bash
# Pruebas del Sprint 2 (TS-07). Requiere el backend en 8083 (modo pruebas) y en 8084 (seguridad activa).
A=${API_PRUEBAS:-http://localhost:8083}/api
S=${API_SEGURA:-http://localhost:8084}/api
J='Content-Type: application/json'
curl -s --retry 30 --retry-connrefused --retry-delay 2 -o /dev/null $A/productos
curl -s --retry 30 --retry-connrefused --retry-delay 2 -o /dev/null $S/productos
cod() { curl -s -o /dev/null -w "%{http_code}" "$@"; }
campo() { python -c "import sys,json;d=json.load(sys.stdin);print($1)"; }
stock() { curl -s "$A/productos?buscar=$1" | campo 'd[0]["stock"]'; }

SUF=$(date +%H%M%S)
echo "== HU-07 Registrar un producto (CP-07)"
P=$(curl -s -H "$J" -d "{\"codigo\":\"PRB-$SUF\",\"nombre\":\"Producto de prueba $SUF\",\"precio\":100.00,\"stockMinimo\":2}" $A/productos)
ID=$(echo "$P" | campo 'd["idProducto"]'); echo "registrado id $ID con stock $(echo "$P" | campo 'd["stock"]')"
echo "código repetido: $(cod -H "$J" -d "{\"codigo\":\"PRB-$SUF\",\"nombre\":\"x\",\"precio\":1,\"stockMinimo\":0}" $A/productos)"
echo "precio -1: $(cod -H "$J" -d '{"codigo":"NEG-1","nombre":"x","precio":-1,"stockMinimo":0}' $A/productos)"

echo "== HU-21 Registrar proveedores (CP-21)"
RUC="20$(date +%d%H%M%S)$((RANDOM%10))"
PV=$(curl -s -H "$J" -d "{\"ruc\":\"$RUC\",\"razonSocial\":\"Proveedor de Prueba\"}" $A/proveedores); IDP=$(echo "$PV" | campo 'd["idProveedor"]'); echo "RUC de 11 dígitos registrado: id $IDP"
echo "RUC de 10 dígitos: $(cod -H "$J" -d '{"ruc":"2010000000","razonSocial":"x"}' $A/proveedores)"
echo "RUC repetido: $(cod -H "$J" -d "{\"ruc\":\"$RUC\",\"razonSocial\":\"x\"}" $A/proveedores)"

echo "== HU-22 Consultar RUC sin servicio configurado (CP-22)"
curl -s $A/proveedores/ruc/$RUC | campo '"disponible:", d["disponible"], "|", d["mensaje"]'

echo "== HU-23 Registrar la entrada de mercadería (CP-23)"
curl -s -H "$J" -d "{\"idProducto\":$ID,\"idProveedor\":$IDP,\"cantidad\":5}" $A/movimientos/entrada | campo '"entrada de", d["cantidad"], "-> stock", d["stockResultante"]'
echo "cantidad 0: $(cod -H "$J" -d "{\"idProducto\":$ID,\"idProveedor\":$IDP,\"cantidad\":0}" $A/movimientos/entrada)"

echo "== HU-24 Registrar la salida de mercadería (CP-24)"
echo "salida de 6 con stock 5: $(cod -H "$J" -d "{\"idProducto\":$ID,\"cantidad\":6,\"motivo\":\"merma\"}" $A/movimientos/salida)"
echo "salida sin motivo: $(cod -H "$J" -d "{\"idProducto\":$ID,\"cantidad\":1}" $A/movimientos/salida)"
curl -s -H "$J" -d "{\"idProducto\":$ID,\"cantidad\":1,\"motivo\":\"producto con falla\"}" $A/movimientos/salida | campo '"salida de", -d["cantidad"], "-> stock", d["stockResultante"]'

echo "== HU-11 a HU-16 Registrar una venta (CP-11 a CP-16)"
ID2=$(curl -s "$A/productos?buscar=PRD-002" | campo 'd[0]["idProducto"]'); S2=$(stock PRD-002)
V=$(curl -s -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID,\"cantidad\":1},{\"idProducto\":$ID2,\"cantidad\":1},{\"idProducto\":$ID,\"cantidad\":1}]}" $A/ventas)
echo "$V" | campo '"venta", d["numeroVenta"], "| estado", d["estado"], "| vendedor", d["vendedor"], "| total S/", d["total"], "| líneas", [(l["codigo"], l["cantidad"]) for l in d["detalles"]]'
echo "stock del producto nuevo después de vender 2: $(stock PRB-$SUF) | stock de PRD-002: $S2 -> $(stock PRD-002)"
echo "venta sin productos: $(cod -H "$J" -d '{"detalles":[]}' $A/ventas)"
echo "cantidad 0: $(cod -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID2,\"cantidad\":0}]}" $A/ventas)"
R=$(curl -s -w " %{http_code}" -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID2,\"cantidad\":1},{\"idProducto\":$ID,\"cantidad\":99}]}" $A/ventas)
echo "venta con un producto sin stock: ${R##* } | ${R% *}" | python -c "import sys,json;t=sys.stdin.read();c,j=t.split(' | ',1);print(c,'|',json.loads(j)['mensaje'])"
echo "stock de PRD-002 sin cambios tras el rechazo: $(stock PRD-002)"

echo "== HU-17 Historial de ventas (CP-17)"
curl -s "$A/ventas?desde=$(date +%F)&hasta=$(date +%F)" | campo '"ventas de hoy:", len(d), "| la más reciente primero:", d[0]["numeroVenta"]'

echo "== HU-04 Restringir funciones según el rol (CP-04), seguridad activa"
tok() { curl -s -H "$J" -d "{\"nombreUsuario\":\"$1\",\"contrasena\":\"123456\"}" $S/auth/login | campo 'd["token"]'; }
TV=$(tok vendedor); TA=$(tok almacenero)
echo "vendedor registra una entrada: $(cod -H "$J" -H "Authorization: Bearer $TV" -d "{\"idProducto\":$ID,\"idProveedor\":$IDP,\"cantidad\":1}" $S/movimientos/entrada)"
echo "almacenero registra una venta: $(cod -H "$J" -H "Authorization: Bearer $TA" -d "{\"detalles\":[{\"idProducto\":$ID,\"cantidad\":1}]}" $S/ventas)"
echo "vendedor registra un producto: $(cod -H "$J" -H "Authorization: Bearer $TV" -d '{"codigo":"X","nombre":"x","precio":1,"stockMinimo":0}' $S/productos)"
echo "almacenero registra un proveedor (permitido): $(cod -H "$J" -H "Authorization: Bearer $TA" -d '{"ruc":"123","razonSocial":"x"}' $S/proveedores) (400 por RUC inválido, no 403)"
echo "vendedor ve solo sus ventas: $(curl -s -H "Authorization: Bearer $TV" $S/ventas | campo 'sorted(set(v["vendedor"] for v in d)) or "sin ventas propias"')"
