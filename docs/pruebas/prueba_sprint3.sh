#!/usr/bin/env bash
# Pruebas del Sprint 3. Requiere el backend en 8083 (modo pruebas) y en 8084 (seguridad activa).
A=${API_PRUEBAS:-http://localhost:8083}/api
S=${API_SEGURA:-http://localhost:8084}/api
J='Content-Type: application/json'
curl -s --retry 30 --retry-connrefused --retry-delay 2 -o /dev/null $A/productos
curl -s --retry 30 --retry-connrefused --retry-delay 2 -o /dev/null $S/productos
cod() { curl -s -o /dev/null -w "%{http_code}" "$@"; }
campo() { python -c "import sys,json;d=json.load(sys.stdin);print($1)"; }

SUF=$(date +%H%M%S)
ID=$(curl -s -H "$J" -d "{\"codigo\":\"S3-$SUF\",\"nombre\":\"Producto sprint 3 $SUF\",\"precio\":100.00,\"stockMinimo\":2}" $A/productos | campo 'd["idProducto"]')
IDP=$(curl -s $A/proveedores | campo 'd[0]["idProveedor"]')
curl -s -o /dev/null -H "$J" -d "{\"idProducto\":$ID,\"idProveedor\":$IDP,\"cantidad\":5}" $A/movimientos/entrada

echo "== HU-06 Consultar el detalle de un producto (CP-06)"
curl -s $A/productos/$ID | campo 'd["codigo"], "| precio", d["precio"], "| stock", d["stock"], "| mínimo", d["stockMinimo"]'
curl -s $A/productos/999999 | campo '"producto inexistente:", d["status"], "|", d["mensaje"]'

echo "== HU-08 Modificar el precio (CP-08)"
V=$(curl -s -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID,\"cantidad\":1}]}" $A/ventas | campo 'd["idVenta"]')
curl -s -X PATCH -H "$J" -d '{"precio":120.00}' $A/productos/$ID/precio | campo '"precio nuevo:", d["precio"]'
curl -s $A/ventas/$V | campo '"la venta anterior conserva:", d["detalles"][0]["precioUnitario"]'
echo "precio -1: $(cod -X PATCH -H "$J" -d '{"precio":-1}' $A/productos/$ID/precio)"

echo "== HU-09 Ajustar el stock (CP-09)"
curl -s -H "$J" -d "{\"idProducto\":$ID,\"cantidadContada\":3,\"motivo\":\"conteo fisico\"}" $A/movimientos/ajuste | campo '"ajuste de", d["cantidad"], "-> stock", d["stockResultante"]'
echo "ajuste sin motivo: $(cod -H "$J" -d "{\"idProducto\":$ID,\"cantidadContada\":4}" $A/movimientos/ajuste)"
echo "conteo -1: $(cod -H "$J" -d "{\"idProducto\":$ID,\"cantidadContada\":-1,\"motivo\":\"x\"}" $A/movimientos/ajuste)"

echo "== HU-18 Consultar el detalle de una venta (CP-18)"
curl -s $A/ventas/$V | campo 'd["numeroVenta"], "| vendedor", d["vendedor"], "| total", d["total"], "| estado", d["estado"]'

echo "== HU-25 Consultar el kardex (CP-25)"
curl -s $A/movimientos/kardex/$ID | campo '[(m["tipo"], m["cantidad"], m["stockResultante"]) for m in d]'
ST=$(curl -s $A/productos/$ID | campo 'd["stock"]')
curl -s $A/movimientos/kardex/$ID | campo '"último stock del kardex:", d[0]["stockResultante"], "| suma de movimientos:", sum(m["cantidad"] for m in d), "| stock actual:", '"$ST"

echo "== HU-19 Ventas simultáneas (CP-19): 10 ventas a la vez sobre 1 unidad"
curl -s -o /dev/null -H "$J" -d "{\"idProducto\":$ID,\"cantidadContada\":1,\"motivo\":\"prueba de concurrencia\"}" $A/movimientos/ajuste
seq 10 | xargs -P 10 -I{} curl -s -o /dev/null -w "%{http_code}\n" -H "$J" -d "{\"detalles\":[{\"idProducto\":$ID,\"cantidad\":1}]}" $A/ventas | sort | uniq -c | tr '\n' ' '; echo
echo "stock final: $(curl -s $A/productos/$ID | campo 'd["stock"]')"

echo "== HU-27 Administrar usuarios (CP-27)"
U="usr$SUF"
curl -s -H "$J" -d "{\"nombreUsuario\":\"$U\",\"nombreCompleto\":\"Usuario de prueba\",\"contrasena\":\"123456\",\"rol\":\"VENDEDOR\"}" $A/usuarios | campo '"creado:", d["nombreUsuario"], d["rol"], "activo", d["activo"], "| incluye contraseña:", "contrasena" in str(d).lower()'
echo "nombre repetido: $(cod -H "$J" -d "{\"nombreUsuario\":\"$U\",\"nombreCompleto\":\"x\",\"contrasena\":\"123456\",\"rol\":\"VENDEDOR\"}" $A/usuarios)"
echo "rol no válido: $(cod -H "$J" -d '{"nombreUsuario":"otro","nombreCompleto":"x","contrasena":"123456","rol":"GERENTE"}' $A/usuarios)"
IDU=$(curl -s $A/usuarios | campo "[u['idUsuario'] for u in d if u['nombreUsuario']=='$U'][0]")
curl -s -X PATCH -H "$J" -d '{"activo":false}' $A/usuarios/$IDU/estado | campo '"deshabilitado, activo:", d["activo"]'
echo "login del usuario deshabilitado: $(cod -H "$J" -d "{\"nombreUsuario\":\"$U\",\"contrasena\":\"123456\"}" $S/auth/login)"

echo "== RNF-02 Seguridad (CP-29)"
PGPASSWORD=${DB_PASSWORD:-1234} "/c/Program Files/PostgreSQL/18/bin/psql.exe" -U postgres -h localhost -d bdmicrostar -tAc "select 'contrasenas cifradas con BCrypt: ' || count(*) filter (where contrasena_hash like '\$2a\$%') || ' de ' || count(*) from usuarios;"
TV=$(curl -s -H "$J" -d '{"nombreUsuario":"vendedor","contrasena":"123456"}' $S/auth/login | campo 'd["token"]')
echo "vendedor administra usuarios: $(cod -H "Authorization: Bearer $TV" $S/usuarios)"
echo "vendedor abre una venta ajena: $(cod -H "Authorization: Bearer $TV" $S/ventas/$V)"
echo "CORS desde otro origen: $(cod -X OPTIONS -H 'Origin: http://otro-sitio.com' -H 'Access-Control-Request-Method: GET' $A/productos)"
echo "CORS desde el frontend: $(cod -X OPTIONS -H 'Origin: http://localhost:4200' -H 'Access-Control-Request-Method: GET' $A/productos)"
