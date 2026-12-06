// Cargo los datos del registro antes de confirmar la accion.
document.addEventListener('DOMContentLoaded', function () {
    const modalConfirmacion = document.getElementById('confirmModal');
    if (modalConfirmacion) {
        modalConfirmacion.addEventListener('show.bs.modal', function (evento) {
            const boton = evento.relatedTarget;
            document.getElementById('modalId').value = boton.getAttribute('data-bs-id');
            document.getElementById('modalDescripcion').textContent = boton.getAttribute('data-bs-descripcion');
        });
    }
    const modalFinalizar = document.getElementById('finalizarAlquilerModal');
    if (modalFinalizar) {
        modalFinalizar.addEventListener('show.bs.modal', function (evento) {
            const boton = evento.relatedTarget;
            const identificador = document.getElementById('finalizarId');
            const fechaSalida = document.getElementById('fechaSalida');
            if (identificador.value !== boton.getAttribute('data-bs-id')) {
                fechaSalida.value = fechaSalida.getAttribute('data-hoy');
            }
            identificador.value = boton.getAttribute('data-bs-id');
            document.getElementById('finalizarDescripcion').textContent = boton.getAttribute('data-bs-descripcion');
            fechaSalida.min = boton.getAttribute('data-bs-inicio');
            document.getElementById('finalizarRetorno').value = boton.getAttribute('data-bs-retorno') || '';
        });
    }
    const modalAsignar = document.getElementById('asignarParqueoModal');
    if (modalAsignar) {
        modalAsignar.addEventListener('show.bs.modal', function (evento) {
            const boton = evento.relatedTarget;
            const identificador = document.getElementById('asignarParqueoId');
            if (identificador.value !== boton.getAttribute('data-bs-id')) {
                document.getElementById('asignarFilial').value = boton.getAttribute('data-bs-filial') || '';
            }
            identificador.value = boton.getAttribute('data-bs-id');
            document.getElementById('asignarParqueoDescripcion').textContent = boton.getAttribute('data-bs-descripcion');
        });
    }
    const modalLiberar = document.getElementById('liberarParqueoModal');
    if (modalLiberar) {
        modalLiberar.addEventListener('show.bs.modal', function (evento) {
            const boton = evento.relatedTarget;
            document.getElementById('liberarParqueoId').value = boton.getAttribute('data-bs-id');
            document.getElementById('liberarParqueoDescripcion').textContent = boton.getAttribute('data-bs-descripcion');
        });
    }
    const llegaEnVehiculo = document.getElementById('llegaEnVehiculo');
    if (llegaEnVehiculo) {
        llegaEnVehiculo.addEventListener('change', function () {
            const placa = document.getElementById('placa');
            const parqueo = document.getElementById('idParqueo');
            placa.disabled = !llegaEnVehiculo.checked;
            parqueo.disabled = !llegaEnVehiculo.checked;
            placa.required = llegaEnVehiculo.checked;
            parqueo.required = llegaEnVehiculo.checked;
            if (!llegaEnVehiculo.checked) {
                placa.value = '';
                parqueo.value = '';
            }
        });
    }
    const tipoDestino = document.getElementById('tipoDestinoMantenimiento');
    if (tipoDestino) {
        function mostrarUbicacion() {
            const esFilial = document.getElementById('destinoFilial').checked;
            const filial = document.getElementById('filialReporte');
            const area = document.getElementById('areaReporte');
            document.getElementById('ubicacionFilial').hidden = !esFilial;
            document.getElementById('ubicacionArea').hidden = esFilial;
            filial.disabled = !esFilial;
            filial.required = esFilial;
            area.disabled = esFilial;
            area.required = !esFilial;
        }
        tipoDestino.addEventListener('change', mostrarUbicacion);
        mostrarUbicacion();
    }
    const estadoReporte = document.getElementById('estadoReporte');
    if (estadoReporte) {
        function mostrarSolucion() {
            const opcion = estadoReporte.options[estadoReporte.selectedIndex];
            const solucion = document.getElementById('solucionReporte');
            document.getElementById('responsableReporte').required = opcion.dataset.pendiente !== 'true';
            if (solucion) {
                const finalizado = opcion.dataset.finalizado === 'true';
                document.getElementById('solucionReporteGrupo').hidden = !finalizado;
                solucion.required = finalizado;
                solucion.disabled = !finalizado;
            }
        }
        estadoReporte.addEventListener('change', mostrarSolucion);
        mostrarSolucion();
    }
    const reabrirFinalizacion = document.getElementById('reabrirFinalizacion');
    if (reabrirFinalizacion) {
        reabrirFinalizacion.click();
    }

});
