package com.MoneyFool.project.service;

import com.MoneyFool.project.dto.spent_dashboard_dtos.SpentByCategoryDTO;
import com.MoneyFool.project.dto.spent_dashboard_dtos.SpentMonthlyDTO;
import com.MoneyFool.project.dto.spent_dashboard_dtos.SpentSummaryDTO;
import com.MoneyFool.project.model.MyUserEntity;
import com.MoneyFool.project.model.Spent;
import com.MoneyFool.project.repository.SpentRepository;
import com.MoneyFool.project.util.AuthUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Genera los datos agregados que consume el dashboard de Spent.
 * Soporta filtrado por rango de meses ({@code from}, {@code to}). Si no se pasa
 * rango, los metodos usan los defaults historicos (mes actual, ultimos 6 meses, etc.).
 */
@Service
public class SpentDashboardService {

    private final SpentRepository spentRepository;
    private final AuthUtils authUtils;

    private static final DateTimeFormatter MONTH_LABEL_FMT =
            DateTimeFormatter.ofPattern("MMM yyyy", new Locale("es", "ES"));

    private static final DateTimeFormatter MONTH_KEY_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM");

    private static final DateTimeFormatter CURRENT_MONTH_FMT =
            DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("es", "ES"));

    public SpentDashboardService(SpentRepository spentRepository, AuthUtils authUtils) {
        this.spentRepository = spentRepository;
        this.authUtils = authUtils;
    }

    // =========================================================================
    // SUMMARY
    // =========================================================================

    /**
     * Devuelve el resumen mostrado en las 4 cards superiores.
     *
     * - Si NO hay ninguna fecha: muestra mes actual + promedio mensual historico.
     * - Si hay al menos una: muestra los totales acumulados del rango (un solo
     *   mes si solo dan una de las dos, o el rango completo si dan ambas).
     */
    public SpentSummaryDTO getSummary(YearMonth from, YearMonth to) {
        List<Spent> all = currentUserSpents();

        if (from == null && to == null) {
            return summaryForCurrentMonth(all);
        }

        // Si solo da una, la usamos como inicio y fin (un unico mes)
        YearMonth start = from != null ? from : to;
        YearMonth end   = to   != null ? to   : from;
        if (start.isAfter(end)) {
            YearMonth tmp = start;
            start = end;
            end = tmp;
        }
        return summaryForRange(all, start, end);
    }

    private SpentSummaryDTO summaryForCurrentMonth(List<Spent> all) {
        YearMonth thisMonth = YearMonth.now();

        Spent current = all.stream()
                .filter(s -> s.getMesAnio() != null && YearMonth.from(s.getMesAnio()).equals(thisMonth))
                .findFirst()
                .orElse(null);

        BigDecimal currentIngresos = current == null ? BigDecimal.ZERO : nz(current.getIngresos());
        BigDecimal currentSpent = current == null ? BigDecimal.ZERO : totalSpentOf(current);
        BigDecimal currentBalance = currentIngresos.subtract(currentSpent);

        BigDecimal avgBalance = BigDecimal.ZERO;
        if (!all.isEmpty()) {
            BigDecimal sum = all.stream()
                    .map(s -> nz(s.getIngresos()).subtract(totalSpentOf(s)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            avgBalance = sum.divide(BigDecimal.valueOf(all.size()), 2, RoundingMode.HALF_UP);
        }

        SpentSummaryDTO dto = new SpentSummaryDTO();
        dto.setCurrentMonthIngresos(currentIngresos);
        dto.setCurrentMonthTotalSpent(currentSpent);
        dto.setCurrentMonthBalance(currentBalance);
        dto.setAverageMonthlyBalance(avgBalance);
        dto.setTotalRecords(all.size());
        dto.setCurrentMonth(capitalize(thisMonth.atDay(1).format(CURRENT_MONTH_FMT)));
        return dto;
    }

    private SpentSummaryDTO summaryForRange(List<Spent> all, YearMonth from, YearMonth to) {
        List<Spent> inRange = all.stream()
                .filter(s -> s.getMesAnio() != null)
                .filter(s -> !YearMonth.from(s.getMesAnio()).isBefore(from))
                .filter(s -> !YearMonth.from(s.getMesAnio()).isAfter(to))
                .collect(Collectors.toList());

        BigDecimal totalIngresos = inRange.stream()
                .map(s -> nz(s.getIngresos()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSpent = inRange.stream()
                .map(this::totalSpentOf)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = totalIngresos.subtract(totalSpent);

        long monthsInRange = ChronoUnit.MONTHS.between(from, to) + 1;
        BigDecimal avgBalance = monthsInRange > 0
                ? balance.divide(BigDecimal.valueOf(monthsInRange), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        SpentSummaryDTO dto = new SpentSummaryDTO();
        dto.setCurrentMonthIngresos(totalIngresos);
        dto.setCurrentMonthTotalSpent(totalSpent);
        dto.setCurrentMonthBalance(balance);
        dto.setAverageMonthlyBalance(avgBalance);
        dto.setTotalRecords(inRange.size());
        dto.setCurrentMonth(
                capitalize(from.atDay(1).format(MONTH_LABEL_FMT))
                        + " - "
                        + capitalize(to.atDay(1).format(MONTH_LABEL_FMT)));
        return dto;
    }

    // =========================================================================
    // MONTHLY (serie temporal con ahorro acumulado)
    // =========================================================================

    /**
     * Devuelve los meses del rango (o los ultimos N si no hay rango), rellenando
     * con 0 los meses sin registro. Cada elemento incluye el ahorro acumulado
     * historico hasta ese mes.
     *
     * Regla de resolucion del rango:
     *   - from y to ambos NO null   -> rango estricto [min(from,to) .. max(from,to)]
     *                                  (si from == to, devuelve UN unico mes)
     *   - solo from no null         -> [from .. from] (un solo mes)
     *   - solo to   no null         -> [to .. to]   (un solo mes)
     *   - ambos null                -> ultimos `months` meses contando hasta hoy
     */
    public List<SpentMonthlyDTO> getMonthly(int months, YearMonth from, YearMonth to) {
        List<Spent> all = currentUserSpents();

        // 1) Resolver el rango efectivo de forma explicita
        YearMonth rangeStart;
        YearMonth rangeEnd;

        if (from != null && to != null) {
            // Ambos: respetar estrictamente el rango (incluso si son iguales)
            rangeStart = from.isAfter(to) ? to : from;
            rangeEnd   = from.isAfter(to) ? from : to;
        } else if (from != null) {
            // Solo from: un unico mes
            rangeStart = from;
            rangeEnd   = from;
        } else if (to != null) {
            // Solo to: un unico mes
            rangeStart = to;
            rangeEnd   = to;
        } else {
            // Nada dado: fallback a los ultimos N meses
            int m = months <= 0 ? 6 : months;
            YearMonth now = YearMonth.now();
            rangeEnd   = now;
            rangeStart = now.minusMonths(m - 1);
        }

        // 2) Index para acceso rapido por mes
        Map<YearMonth, Spent> byMonth = all.stream()
                .filter(s -> s.getMesAnio() != null)
                .collect(Collectors.toMap(
                        s -> YearMonth.from(s.getMesAnio()),
                        s -> s,
                        (a, b) -> a
                ));

        // 3) Balance historico base: suma de balances con mes < rangeStart
        BigDecimal historicalBase = all.stream()
                .filter(s -> s.getMesAnio() != null
                        && YearMonth.from(s.getMesAnio()).isBefore(rangeStart))
                .map(s -> nz(s.getIngresos()).subtract(totalSpentOf(s)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4) Recorrer mes a mes y acumular
        List<SpentMonthlyDTO> result = new ArrayList<>();
        BigDecimal runningCumulative = historicalBase;

        YearMonth ym = rangeStart;
        while (!ym.isAfter(rangeEnd)) {
            Spent s = byMonth.get(ym);

            BigDecimal ingresos = s == null ? BigDecimal.ZERO : nz(s.getIngresos());
            BigDecimal spent = s == null ? BigDecimal.ZERO : totalSpentOf(s);
            BigDecimal balance = ingresos.subtract(spent);

            runningCumulative = runningCumulative.add(balance);

            SpentMonthlyDTO m = new SpentMonthlyDTO();
            m.setMonth(ym.format(MONTH_KEY_FMT));
            m.setMonthLabel(capitalize(ym.atDay(1).format(MONTH_LABEL_FMT)));
            m.setIngresos(ingresos);
            m.setTotalSpent(spent);
            m.setBalance(balance);
            m.setCumulativeBalance(runningCumulative);
            result.add(m);

            ym = ym.plusMonths(1);
        }
        return result;
    }

    // =========================================================================
    // BY CATEGORY (doughnut)
    // =========================================================================

    /**
     * Distribucion de gastos por categoria agrupada.
     * - Si hay al menos una fecha, filtra por el rango (un solo mes si solo dan una).
     * - Si no, aplica onlyCurrentMonth o devuelve el acumulado total.
     */
    public List<SpentByCategoryDTO> getByCategory(boolean onlyCurrentMonth,
                                                   YearMonth from,
                                                   YearMonth to) {
        List<Spent> all = currentUserSpents();

        if (from != null || to != null) {
            // Al menos una fecha dada: filtrar por rango (un mes si solo viene una)
            YearMonth start = from != null ? from : to;
            YearMonth end   = to   != null ? to   : from;
            if (start.isAfter(end)) {
                YearMonth tmp = start;
                start = end;
                end = tmp;
            }
            final YearMonth s0 = start;
            final YearMonth e0 = end;
            all = all.stream()
                    .filter(s -> s.getMesAnio() != null)
                    .filter(s -> !YearMonth.from(s.getMesAnio()).isBefore(s0))
                    .filter(s -> !YearMonth.from(s.getMesAnio()).isAfter(e0))
                    .collect(Collectors.toList());
        } else if (onlyCurrentMonth) {
            YearMonth thisMonth = YearMonth.now();
            all = all.stream()
                    .filter(s -> s.getMesAnio() != null
                            && YearMonth.from(s.getMesAnio()).equals(thisMonth))
                    .collect(Collectors.toList());
        }

        BigDecimal vivienda      = sum(all, s -> nz(s.getHipoteca()).add(nz(s.getAlquiler())));
        BigDecimal suministros   = sum(all, s -> nz(s.getLuz()).add(nz(s.getAgua())).add(nz(s.getWifi())).add(nz(s.getGas())));
        BigDecimal transporte    = sum(all, s -> nz(s.getGasolina()).add(nz(s.getTransportePublico())));
        BigDecimal alimentacion  = sum(all, s -> nz(s.getRestaurante()).add(nz(s.getComida())));
        BigDecimal servicios     = sum(all, s -> nz(s.getGimnasio()).add(nz(s.getTelefono())));
        BigDecimal seguros       = sum(all, s -> nz(s.getSeguroSalud()).add(nz(s.getSeguroHogar())).add(nz(s.getSeguroCoche())));
        BigDecimal otros         = sum(all, s -> nz(s.getOtrosPrestamos()).add(nz(s.getOtrosGastos())).add(nz(s.getInversiones())).add(nz(s.getViajes())));

        List<SpentByCategoryDTO> result = new ArrayList<>();
        result.add(new SpentByCategoryDTO("Vivienda", vivienda));
        result.add(new SpentByCategoryDTO("Suministros", suministros));
        result.add(new SpentByCategoryDTO("Transporte", transporte));
        result.add(new SpentByCategoryDTO("Alimentación", alimentacion));
        result.add(new SpentByCategoryDTO("Servicios", servicios));
        result.add(new SpentByCategoryDTO("Seguros", seguros));
        result.add(new SpentByCategoryDTO("Otros", otros));
        return result;
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private List<Spent> currentUserSpents() {
        MyUserEntity user = authUtils.getCurrentUser();
        Long ownerId = user.getOwner() != null ? user.getOwner().getId() : user.getId();
        return spentRepository.findByOwnerId(ownerId);
    }

    private BigDecimal totalSpentOf(Spent s) {
        return nz(s.getHipoteca())
                .add(nz(s.getAlquiler()))
                .add(nz(s.getLuz()))
                .add(nz(s.getAgua()))
                .add(nz(s.getWifi()))
                .add(nz(s.getGas()))
                .add(nz(s.getGasolina()))
                .add(nz(s.getTransportePublico()))
                .add(nz(s.getRestaurante()))
                .add(nz(s.getComida()))
                .add(nz(s.getGimnasio()))
                .add(nz(s.getTelefono()))
                .add(nz(s.getSeguroSalud()))
                .add(nz(s.getSeguroHogar()))
                .add(nz(s.getSeguroCoche()))
                .add(nz(s.getOtrosPrestamos()))
                .add(nz(s.getOtrosGastos()))
                .add(nz(s.getInversiones()))
                .add(nz(s.getViajes()));
    }

    private BigDecimal sum(List<Spent> list, java.util.function.Function<Spent, BigDecimal> f) {
        return list.stream().map(f).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
