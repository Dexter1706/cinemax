// CineMax — cambio de tema y resumen de la selección de sillas.

(function () {
    // ---------- Tema: claro (rojo, blanco, dorado) / oscuro (rojo, negro, dorado) ----------
    function aplicarTema(tema) {
        document.documentElement.setAttribute('data-theme', tema);
        document.documentElement.setAttribute('data-bs-theme', tema === 'oscuro' ? 'dark' : 'light');
        document.querySelectorAll('.cm-tema-btn').forEach(function (b) {
            b.textContent = tema === 'oscuro' ? '☀' : '☾';
            b.title = tema === 'oscuro' ? 'Cambiar a rojo, blanco y dorado' : 'Cambiar a rojo, negro y dorado';
        });
    }

    function temaActual() {
        return document.documentElement.getAttribute('data-theme') || 'claro';
    }

    document.addEventListener('DOMContentLoaded', function () {
        aplicarTema(temaActual());

        document.querySelectorAll('.cm-tema-btn').forEach(function (b) {
            b.addEventListener('click', function () {
                var nuevo = temaActual() === 'oscuro' ? 'claro' : 'oscuro';
                try { localStorage.setItem('cm-tema', nuevo); } catch (e) { /* sin almacenamiento */ }
                aplicarTema(nuevo);
            });
        });

        // ---------- Cambio en la venta de confitería ----------
        var formConf = document.querySelector('form[data-total]');
        if (formConf) {
            var totalConf = Number(formConf.getAttribute('data-total')) || 0;
            var recibidoConf = document.getElementById('valorRecibidoConf');
            var cambioConf = document.getElementById('cm-cambio-conf');
            var fmt = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 });
            if (recibidoConf && cambioConf) {
                recibidoConf.addEventListener('input', function () {
                    var r = Number(recibidoConf.value) || 0;
                    cambioConf.textContent = r >= totalConf && totalConf > 0 ? fmt.format(r - totalConf) : '—';
                });
            }
        }

        // ---------- Resumen de la compra en el mapa de sillas ----------
        var form = document.querySelector('form[data-precio]');
        if (!form) return;

        var precio = Number(form.getAttribute('data-precio')) || 0;
        var pesos = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 });
        var salidaSillas = document.getElementById('cm-seleccion');
        var salidaTotal = document.getElementById('cm-total');
        var recibido = document.getElementById('valorRecibido');
        var salidaCambio = document.getElementById('cm-cambio');
        var boton = form.querySelector('button[type="submit"]');

        function actualizar() {
            var marcadas = Array.prototype.slice.call(form.querySelectorAll('.cm-asiento-input:checked'));
            var etiquetas = marcadas.map(function (i) { return i.getAttribute('data-etiqueta'); });
            var total = marcadas.length * precio;

            if (salidaSillas) salidaSillas.textContent = etiquetas.length ? etiquetas.join(', ') : 'Ninguna';
            if (salidaTotal) salidaTotal.textContent = pesos.format(total);
            if (recibido && salidaCambio) {
                var r = Number(recibido.value) || 0;
                salidaCambio.textContent = r >= total && total > 0 ? pesos.format(r - total) : '—';
            }
            if (boton) boton.disabled = marcadas.length === 0;
        }

        form.addEventListener('change', actualizar);
        if (recibido) recibido.addEventListener('input', actualizar);
        actualizar();
    });
})();
