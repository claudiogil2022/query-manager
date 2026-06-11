-- =============================================================
-- QUERY MANAGER – SEED DATA
-- =============================================================

-- -------------------------------------------------------------
-- METADATA: Entities
--   transaction (1), instrument (2), party (3),
--   counterparty (4) = PARTY via COUNTERPARTY_ID,
--   issuer       (5) = PARTY via ISSUER_ID
-- -------------------------------------------------------------
INSERT INTO META_ENTITY VALUES (1, 'transaction',  'TRANSACTION', 't',   'Investment transaction record');
INSERT INTO META_ENTITY VALUES (2, 'instrument',   'INSTRUMENT',  'i',   'Financial instrument');
INSERT INTO META_ENTITY VALUES (3, 'party',        'PARTY',       'p',   'Market participant (base entity)');
INSERT INTO META_ENTITY VALUES (4, 'counterparty', 'PARTY',       'cp',  'Transaction counterparty (joined via COUNTERPARTY_ID)');
INSERT INTO META_ENTITY VALUES (5, 'issuer',       'PARTY',       'iss', 'Instrument issuer (joined via ISSUER_ID)');

-- -------------------------------------------------------------
-- METADATA: Fields – transaction (entity_id = 1)
-- -------------------------------------------------------------
INSERT INTO META_FIELD VALUES (101, 1, 'txnId',         'TXN_ID',          'NUMBER',    1, 0, 1, 1);
INSERT INTO META_FIELD VALUES (102, 1, 'txnDate',        'TXN_DATE',        'DATE',      0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (103, 1, 'txnType',        'TXN_TYPE',        'STRING',    0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (104, 1, 'quantity',       'QUANTITY',        'NUMBER',    0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (105, 1, 'price',          'PRICE',           'NUMBER',    0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (106, 1, 'amount',         'AMOUNT',          'NUMBER',    0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (107, 1, 'currency',       'CURRENCY',        'STRING',    0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (108, 1, 'status',         'STATUS',          'STRING',    0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (109, 1, 'settlementDate', 'SETTLEMENT_DATE', 'DATE',      0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (110, 1, 'portfolioId',    'PORTFOLIO_ID',    'NUMBER',    0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (111, 1, 'instrumentId',   'INSTRUMENT_ID',   'NUMBER',    0, 1, 1, 0);
INSERT INTO META_FIELD VALUES (112, 1, 'counterpartyId', 'COUNTERPARTY_ID', 'NUMBER',    0, 1, 1, 0);
INSERT INTO META_FIELD VALUES (113, 1, 'createdAt',      'CREATED_AT',      'TIMESTAMP', 0, 0, 1, 1);

-- METADATA: Fields – instrument (entity_id = 2)
INSERT INTO META_FIELD VALUES (201, 2, 'instrumentId',   'INSTRUMENT_ID',   'NUMBER', 1, 0, 1, 1);
INSERT INTO META_FIELD VALUES (202, 2, 'ticker',         'TICKER',          'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (203, 2, 'instrumentName', 'INSTRUMENT_NAME', 'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (204, 2, 'instrumentType', 'INSTRUMENT_TYPE', 'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (205, 2, 'assetClass',     'ASSET_CLASS',     'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (206, 2, 'issuerId',       'ISSUER_ID',       'NUMBER', 0, 1, 1, 0);
INSERT INTO META_FIELD VALUES (207, 2, 'currency',       'CURRENCY',        'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (208, 2, 'maturityDate',   'MATURITY_DATE',   'DATE',   0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (209, 2, 'couponRate',     'COUPON_RATE',     'NUMBER', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (210, 2, 'nominalValue',   'NOMINAL_VALUE',   'NUMBER', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (211, 2, 'isActive',       'IS_ACTIVE',       'NUMBER', 0, 0, 1, 1);

-- METADATA: Fields – party (entity_id = 3)
INSERT INTO META_FIELD VALUES (301, 3, 'partyId',   'PARTY_ID',   'NUMBER', 1, 0, 1, 1);
INSERT INTO META_FIELD VALUES (302, 3, 'partyName', 'PARTY_NAME', 'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (303, 3, 'partyType', 'PARTY_TYPE', 'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (304, 3, 'taxId',     'TAX_ID',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (305, 3, 'country',   'COUNTRY',    'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (306, 3, 'sector',    'SECTOR',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (307, 3, 'rating',    'RATING',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (308, 3, 'isActive',  'IS_ACTIVE',  'NUMBER', 0, 0, 1, 1);

-- METADATA: Fields – counterparty (entity_id = 4) – same columns as PARTY
INSERT INTO META_FIELD VALUES (401, 4, 'partyId',   'PARTY_ID',   'NUMBER', 1, 0, 1, 1);
INSERT INTO META_FIELD VALUES (402, 4, 'partyName', 'PARTY_NAME', 'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (403, 4, 'partyType', 'PARTY_TYPE', 'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (404, 4, 'taxId',     'TAX_ID',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (405, 4, 'country',   'COUNTRY',    'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (406, 4, 'sector',    'SECTOR',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (407, 4, 'rating',    'RATING',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (408, 4, 'isActive',  'IS_ACTIVE',  'NUMBER', 0, 0, 1, 1);

-- METADATA: Fields – issuer (entity_id = 5) – same columns as PARTY
INSERT INTO META_FIELD VALUES (501, 5, 'partyId',   'PARTY_ID',   'NUMBER', 1, 0, 1, 1);
INSERT INTO META_FIELD VALUES (502, 5, 'partyName', 'PARTY_NAME', 'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (503, 5, 'partyType', 'PARTY_TYPE', 'STRING', 0, 0, 1, 1);
INSERT INTO META_FIELD VALUES (504, 5, 'taxId',     'TAX_ID',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (505, 5, 'country',   'COUNTRY',    'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (506, 5, 'sector',    'SECTOR',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (507, 5, 'rating',    'RATING',     'STRING', 0, 1, 1, 1);
INSERT INTO META_FIELD VALUES (508, 5, 'isActive',  'IS_ACTIVE',  'NUMBER', 0, 0, 1, 1);

-- -------------------------------------------------------------
-- METADATA: Relationships
--   TRANSACTION → INSTRUMENT    via INSTRUMENT_ID
--   TRANSACTION → COUNTERPARTY  via COUNTERPARTY_ID → PARTY_ID
--   INSTRUMENT  → ISSUER        via ISSUER_ID → PARTY_ID
-- -------------------------------------------------------------
INSERT INTO META_RELATIONSHIP VALUES (1, 1, 2, 'INSTRUMENT_ID',   'INSTRUMENT_ID', 'LEFT');
INSERT INTO META_RELATIONSHIP VALUES (2, 1, 4, 'COUNTERPARTY_ID', 'PARTY_ID',      'LEFT');
INSERT INTO META_RELATIONSHIP VALUES (3, 2, 5, 'ISSUER_ID',       'PARTY_ID',      'LEFT');

-- -------------------------------------------------------------
-- METADATA: Comparators  (alias names match the API spec)
-- -------------------------------------------------------------

-- STRING
INSERT INTO META_COMPARATOR VALUES (1,  'STRING', 'equals',     '=',          'Equal to value',          1, 0);
INSERT INTO META_COMPARATOR VALUES (2,  'STRING', 'notEquals',  '<>',         'Not equal to value',      1, 0);
INSERT INTO META_COMPARATOR VALUES (3,  'STRING', 'like',       'LIKE',       'SQL LIKE pattern',        1, 0);
INSERT INTO META_COMPARATOR VALUES (4,  'STRING', 'notLike',    'NOT LIKE',   'SQL NOT LIKE pattern',    1, 0);
INSERT INTO META_COMPARATOR VALUES (5,  'STRING', 'in',         'IN',         'Value in list',           1, 1);
INSERT INTO META_COMPARATOR VALUES (6,  'STRING', 'notIn',      'NOT IN',     'Value not in list',       1, 1);
INSERT INTO META_COMPARATOR VALUES (7,  'STRING', 'isNull',     'IS NULL',    'Field is null',           0, 0);
INSERT INTO META_COMPARATOR VALUES (8,  'STRING', 'isNotNull',  'IS NOT NULL','Field is not null',       0, 0);

-- NUMBER
INSERT INTO META_COMPARATOR VALUES (11, 'NUMBER', 'equals',        '=',          'Equal to value',          1, 0);
INSERT INTO META_COMPARATOR VALUES (12, 'NUMBER', 'notEquals',     '<>',         'Not equal to value',      1, 0);
INSERT INTO META_COMPARATOR VALUES (13, 'NUMBER', 'greaterThan',   '>',          'Greater than value',      1, 0);
INSERT INTO META_COMPARATOR VALUES (14, 'NUMBER', 'lessThan',      '<',          'Less than value',         1, 0);
INSERT INTO META_COMPARATOR VALUES (15, 'NUMBER', 'greaterOrEqual','>=',         'Greater or equal',        1, 0);
INSERT INTO META_COMPARATOR VALUES (16, 'NUMBER', 'lessOrEqual',   '<=',         'Less or equal',           1, 0);
INSERT INTO META_COMPARATOR VALUES (17, 'NUMBER', 'between',       'BETWEEN',    'Between two values',      1, 1);
INSERT INTO META_COMPARATOR VALUES (18, 'NUMBER', 'in',            'IN',         'Value in list',           1, 1);
INSERT INTO META_COMPARATOR VALUES (19, 'NUMBER', 'notIn',         'NOT IN',     'Value not in list',       1, 1);
INSERT INTO META_COMPARATOR VALUES (20, 'NUMBER', 'isNull',        'IS NULL',    'Field is null',           0, 0);
INSERT INTO META_COMPARATOR VALUES (21, 'NUMBER', 'isNotNull',     'IS NOT NULL','Field is not null',       0, 0);

-- DATE
INSERT INTO META_COMPARATOR VALUES (31, 'DATE', 'equals',        '=',          'Equal to date',           1, 0);
INSERT INTO META_COMPARATOR VALUES (32, 'DATE', 'notEquals',     '<>',         'Not equal to date',       1, 0);
INSERT INTO META_COMPARATOR VALUES (33, 'DATE', 'greaterThan',   '>',          'After date',              1, 0);
INSERT INTO META_COMPARATOR VALUES (34, 'DATE', 'lessThan',      '<',          'Before date',             1, 0);
INSERT INTO META_COMPARATOR VALUES (35, 'DATE', 'greaterOrEqual','>=',         'On or after date',        1, 0);
INSERT INTO META_COMPARATOR VALUES (36, 'DATE', 'lessOrEqual',   '<=',         'On or before date',       1, 0);
INSERT INTO META_COMPARATOR VALUES (37, 'DATE', 'between',       'BETWEEN',    'Between two dates',       1, 1);
INSERT INTO META_COMPARATOR VALUES (38, 'DATE', 'isNull',        'IS NULL',    'Field is null',           0, 0);
INSERT INTO META_COMPARATOR VALUES (39, 'DATE', 'isNotNull',     'IS NOT NULL','Field is not null',       0, 0);

-- TIMESTAMP
INSERT INTO META_COMPARATOR VALUES (41, 'TIMESTAMP', 'equals',        '=',          'Equal to timestamp',      1, 0);
INSERT INTO META_COMPARATOR VALUES (42, 'TIMESTAMP', 'notEquals',     '<>',         'Not equal to timestamp',  1, 0);
INSERT INTO META_COMPARATOR VALUES (43, 'TIMESTAMP', 'greaterThan',   '>',          'After timestamp',         1, 0);
INSERT INTO META_COMPARATOR VALUES (44, 'TIMESTAMP', 'lessThan',      '<',          'Before timestamp',        1, 0);
INSERT INTO META_COMPARATOR VALUES (45, 'TIMESTAMP', 'greaterOrEqual','>=',         'On or after timestamp',   1, 0);
INSERT INTO META_COMPARATOR VALUES (46, 'TIMESTAMP', 'lessOrEqual',   '<=',         'On or before timestamp',  1, 0);
INSERT INTO META_COMPARATOR VALUES (47, 'TIMESTAMP', 'isNull',        'IS NULL',    'Field is null',           0, 0);
INSERT INTO META_COMPARATOR VALUES (48, 'TIMESTAMP', 'isNotNull',     'IS NOT NULL','Field is not null',       0, 0);

-- =============================================================
-- BUSINESS DATA  (per VMetrix spec)
-- =============================================================

-- PARTY (10 records)
INSERT INTO PARTY VALUES (1,  'Banco de Chile',            'COUNTERPARTY', '97-004-000-5', 'CL', 'Banking',    'AA',  1);
INSERT INTO PARTY VALUES (2,  'Tesoreria General',         'ISSUER',       '60-805-000-0', 'CL', 'Government', 'AAA', 1);
INSERT INTO PARTY VALUES (3,  'Falabella S.A.',            'ISSUER',       '90-743-000-0', 'CL', 'Retail',     'A+',  1);
INSERT INTO PARTY VALUES (4,  'BTG Pactual',               'BROKER',       '30-306-294-3', 'BR', 'Banking',    'AA-', 1);
INSERT INTO PARTY VALUES (5,  'Goldman Sachs',             'COUNTERPARTY', '13-5108880',   'US', 'Banking',    'A+',  1);
INSERT INTO PARTY VALUES (6,  'Ecopetrol S.A.',            'ISSUER',       '899999068-1',  'CO', 'Energy',     'BBB', 1);
INSERT INTO PARTY VALUES (7,  'Corp. Nacional del Cobre',  'ISSUER',       '61-704-000-K', 'CL', 'Mining',     'A+',  1);
INSERT INTO PARTY VALUES (8,  'AFP Habitat',               'COUNTERPARTY', '98-000-100-8', 'CL', 'Pension',    'AA+', 1);
INSERT INTO PARTY VALUES (9,  'Itau Unibanco',             'BROKER',       '60-872-504-4', 'BR', 'Banking',    'AA-', 1);
INSERT INTO PARTY VALUES (10, 'Inactive Corp',             'COUNTERPARTY', '99-999-999-9', 'CL', 'Other',      'NR',  0);

-- INSTRUMENT (8 records)
INSERT INTO INSTRUMENT VALUES (1, 'BTP-0230',  'Bono Tesoreria 2030',  'BOND',    'FIXED_INCOME', 2, 'CLP', DATE '2030-07-01', 3.50, NULL, 1);
INSERT INTO INSTRUMENT VALUES (2, 'BCU-0528',  'BCU 5Y UF 2028',       'BOND',    'FIXED_INCOME', 2, 'CLF', DATE '2028-05-15', 2.80, NULL, 1);
INSERT INTO INSTRUMENT VALUES (3, 'FALABELLA', 'Falabella Equity',      'EQUITY',  'EQUITY',       3, 'CLP', NULL,              0,    NULL, 1);
INSERT INTO INSTRUMENT VALUES (4, 'ECO-2031',  'Ecopetrol Bond 2031',   'BOND',    'FIXED_INCOME', 6, 'USD', DATE '2031-11-20', 5.25, NULL, 1);
INSERT INTO INSTRUMENT VALUES (5, 'CODELCO29', 'Codelco Bond 2029',     'BOND',    'FIXED_INCOME', 7, 'USD', DATE '2029-03-15', 4.10, NULL, 1);
INSERT INTO INSTRUMENT VALUES (6, 'FONDO-A',   'Fondo Mutuo Alpha',     'FUND',    'ALTERNATIVES', 1, 'CLP', NULL,              0,    NULL, 1);
INSERT INTO INSTRUMENT VALUES (7, 'USD-DEP',   'USD Time Deposit 90d',  'DEPOSIT', 'FIXED_INCOME', 5, 'USD', DATE '2026-07-15', 5.40, NULL, 1);
INSERT INTO INSTRUMENT VALUES (8, 'OLD-BOND',  'Expired Bond 2020',     'BOND',    'FIXED_INCOME', 3, 'CLP', DATE '2020-01-01', 6.00, NULL, 0);

-- TRANSACTION (15 records)
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (1,  DATE '2026-01-10', 'BUY',      50000,    98.50,  4925000,  'CLP', 'SETTLED',   DATE '2026-01-12', 100, 1, 1);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (2,  DATE '2026-01-15', 'BUY',      10000,    102.30, 1023000,  'CLF', 'SETTLED',   DATE '2026-01-17', 100, 2, 1);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (3,  DATE '2026-01-20', 'BUY',      5000,     2350,   11750000, 'CLP', 'SETTLED',   DATE '2026-01-22', 200, 3, 4);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (4,  DATE '2026-02-01', 'BUY',      2000000,  99.75,  1995000,  'USD', 'SETTLED',   DATE '2026-02-03', 100, 4, 5);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (5,  DATE '2026-02-10', 'BUY',      3000000,  100.10, 3003000,  'USD', 'SETTLED',   DATE '2026-02-12', 100, 5, 5);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (6,  DATE '2026-02-15', 'SELL',     25000,    99.20,  2480000,  'CLP', 'SETTLED',   DATE '2026-02-17', 100, 1, 8);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (7,  DATE '2026-03-01', 'BUY',      100000,   10.50,  1050000,  'CLP', 'APPROVED',  DATE '2026-03-03', 200, 6, 1);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (8,  DATE '2026-03-05', 'COUPON',   50000,    3.50,   1750,     'CLP', 'SETTLED',   DATE '2026-03-05', 100, 1, 2);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (9,  DATE '2026-03-10', 'BUY',      5000000,  100.00, 5000000,  'USD', 'PENDING',   NULL,              300, 7, 5);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (10, DATE '2026-03-15', 'SELL',     2500,     2480,   6200000,  'CLP', 'PENDING',   NULL,              200, 3, 9);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (11, DATE '2026-03-20', 'DIVIDEND', 5000,     120,    600000,   'CLP', 'SETTLED',   DATE '2026-03-22', 200, 3, 3);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (12, DATE '2026-04-01', 'BUY',      1000000,  98.90,  989000,   'USD', 'APPROVED',  DATE '2026-04-03', 300, 4, 4);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (13, DATE '2026-04-05', 'MATURITY', 100000,   100.00, 10000000, 'CLP', 'SETTLED',   DATE '2026-04-05', 100, 8, 3);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (14, DATE '2026-04-10', 'SELL',     1500000,  100.50, 1507500,  'USD', 'CANCELLED', DATE '2026-04-12', 100, 5, 5);
INSERT INTO TRANSACTION (TXN_ID, TXN_DATE, TXN_TYPE, QUANTITY, PRICE, AMOUNT, CURRENCY, STATUS, SETTLEMENT_DATE, PORTFOLIO_ID, INSTRUMENT_ID, COUNTERPARTY_ID)
VALUES (15, DATE '2026-04-12', 'BUY',      20000,    101.20, 2024000,  'CLF', 'PENDING',   NULL,              100, 2, 8);
