#!/usr/bin/env bash
# Pruebas del Sprint 1. Requiere dos instancias del backend:
#   8083 en modo pruebas (app.seguridad.activa=false)
#   8084 con seguridad activa (app.seguridad.activa=true)
A=${API_PRUEBAS:-http://localhost:8083}
S=${API_SEGURA:-http://localhost:8084}
C="curl -s --retry 30 --retry-connrefused --retry-delay 2"
codigo() { curl -s -o /dev/null -w "%{http_code}" "$@"; }

echo "CP-05 HU-05 listar productos (modo pruebas, sin token): $(codigo $A/api/productos)"
echo "CP-05 HU-05 buscar 'PRD-001': $($C "$A/api/productos?buscar=PRD-001" | python -c 'import sys,json;print([p["nombre"] for p in json.load(sys.stdin)])')"
echo "Swagger disponible: $(codigo $A/v3/api-docs)"
$C -o /dev/null $S/api/productos
echo "CP-02 HU-02 sin token (seguridad activa): $(codigo $S/api/productos)"
echo "CP-02 HU-02 token alterado: $(codigo -H 'Authorization: Bearer abc.def.ghi' $S/api/productos)"
echo "CP-01 HU-01 contraseña incorrecta: $(codigo -H 'Content-Type: application/json' -d '{"nombreUsuario":"vendedor","contrasena":"mala"}' $S/api/auth/login)"
R=$(curl -s -H 'Content-Type: application/json' -d '{"nombreUsuario":"vendedor","contrasena":"123456"}' $S/api/auth/login)
T=$(echo "$R" | python -c 'import sys,json;print(json.load(sys.stdin)["token"])')
echo "CP-01 HU-01 credenciales correctas: rol $(echo "$R" | python -c 'import sys,json;d=json.load(sys.stdin);print(d["rol"], "| vence", d["vence"])')"
echo "CP-02 HU-02 con token válido: $(codigo -H "Authorization: Bearer $T" $S/api/productos)"
echo "CP-03 HU-03 vencimiento: $(echo "$T" | python -c 'import sys,json,base64;p=sys.stdin.read().split(".")[1];p+="="*(-len(p)%4);d=json.loads(base64.urlsafe_b64decode(p));print("duración", (d["exp"]-d["iat"])//60, "minutos")')"
