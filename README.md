#Registrar venta

INICIO registrarRenta(customerId, vehicleId, startDate, expectedEndDate, employeeNumber)
    SI expectedEndDate < startDate ENTONCES
        LANZAR Error("Fecha de devolución inválida")
    FIN SI

    cliente <- buscarCliente(customerId)
    vehiculo <- buscarVehiculo(vehicleId)

    SI vehiculo.status != "AVAILABLE" ENTONCES
        LANZAR Error("Vehículo no disponible")
    FIN SI

    dias <- MAX(1, diferenciaEnDias(startDate, expectedEndDate))
    total <- dias * vehiculo.dailyRate

    vehiculo.status <- "RENTED"
    guardar(vehiculo)

    renta <- crearRenta(cliente, vehiculo, employeeNumber, startDate, expectedEndDate, total, "ACTIVE")
    RETORNAR guardar(renta)
FIN

#Registrar devolucion

INICIO registrarDevolucion(rentalId, actualReturnDate, nextVehicleStatus)
    renta <- buscarRenta(rentalId)

    SI renta.status != "ACTIVE" ENTONCES
        LANZAR Error("La renta ya fue finalizada")
    FIN SI

    SI nextVehicleStatus NO ESTA EN ["AVAILABLE", "MAINTENANCE"] ENTONCES
        LANZAR Error("Estado de vehículo inválido")
    FIN SI

    renta.actualReturnDate <- actualReturnDate
    renta.status <- "COMPLETED"
    renta.vehiculo.status <- nextVehicleStatus

    guardar(renta.vehiculo)
    RETORNAR guardar(renta)
FIN