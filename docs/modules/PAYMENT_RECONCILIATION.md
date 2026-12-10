# Payment & Fare Reconciliation

- Dynamic load-factor multipliers adjust base fares in `FareEngineServiceImpl`.
- Coupons validate active window, usage limits, and minimum spend.
- Successful captures generate sequential tax invoices.
