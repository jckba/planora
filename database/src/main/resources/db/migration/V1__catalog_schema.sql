CREATE EXTENSION IF NOT EXISTS citext;

CREATE TABLE currency
(
    id             SMALLINT PRIMARY KEY,

    code           CHAR(3)     NOT NULL,

    name           VARCHAR(60) NOT NULL,

    symbol         VARCHAR(8)  NOT NULL,

    decimal_places SMALLINT    NOT NULL,

    active         BOOLEAN     NOT NULL DEFAULT TRUE,

    CONSTRAINT uk_currency_code
        UNIQUE (code),

    CONSTRAINT chk_currency_decimal_places
        CHECK (decimal_places BETWEEN 0 AND 4)
);

COMMENT ON TABLE currency IS
    'ISO 4217 currency catalog.';

COMMENT ON COLUMN currency.id IS
    'Internal identifier.';

COMMENT ON COLUMN currency.code IS
    'ISO 4217 alphabetic code.';

COMMENT ON COLUMN currency.name IS
    'Currency display name.';

COMMENT ON COLUMN currency.symbol IS
    'Currency symbol.';

COMMENT ON COLUMN currency.decimal_places IS
    'Number of decimal places used by the currency.';


CREATE TABLE account_type
(
    id   SMALLINT PRIMARY KEY,

    code VARCHAR(40) NOT NULL,

    name VARCHAR(60) NOT NULL,

    CONSTRAINT uk_account_type_code
        UNIQUE (code)
);

COMMENT ON TABLE account_type IS
    'Catalog of supported account types.';

COMMENT ON COLUMN account_type.id IS
    'Internal identifier.';

COMMENT ON COLUMN account_type.code IS
    'Stable business identifier.';

COMMENT ON COLUMN account_type.name IS
    'Display name.';


INSERT INTO account_type (id, code, name)
VALUES (1, 'CASH', 'Cash'),
       (2, 'BANK', 'Bank'),
       (3, 'DIGITAL_WALLET', 'Digital Wallet');


INSERT INTO currency (id,
                      code,
                      name,
                      symbol,
                      decimal_places,
                      active)
VALUES (1, 'PEN', 'Peruvian Sol', 'S/', 2, true),
       (2, 'USD', 'US Dollar', '$', 2, true),
       (3, 'EUR', 'Euro', '€', 2, true),
       (4, 'AED', 'United Arab Emirates Dirham', 'د.إ', 2, false),
       (5, 'AFN', 'Afghan Afghani', '؋', 2, false),
       (6, 'ALL', 'Albanian Lek', 'L', 2, false),
       (7, 'AMD', 'Armenian Dram', '֏', 2, false),
       (8, 'ANG', 'Netherlands Antillean Guilder', 'ƒ', 2, false),
       (9, 'AOA', 'Angolan Kwanza', 'Kz', 2, false),
       (10, 'ARS', 'Argentine Peso', '$', 2, false),
       (11, 'AUD', 'Australian Dollar', '$', 2, false),
       (12, 'AWG', 'Aruban Florin', 'ƒ', 2, false),
       (13, 'AZN', 'Azerbaijani Manat', '₼', 2, false),
       (14, 'BAM', 'Bosnia and Herzegovina Convertible Mark', 'KM', 2, false),
       (15, 'BBD', 'Barbados Dollar', '$', 2, false),
       (16, 'BDT', 'Bangladeshi Taka', '৳', 2, false),
       (17, 'BGN', 'Bulgarian Lev', 'лв', 2, false),
       (18, 'BHD', 'Bahraini Dinar', '.د.ب', 3, false),
       (19, 'BIF', 'Burundian Franc', 'FBu', 0, false),
       (20, 'BMD', 'Bermudian Dollar', '$', 2, false),
       (21, 'BND', 'Brunei Dollar', '$', 2, false),
       (22, 'BOB', 'Bolivian Boliviano', 'Bs.', 2, false),
       (23, 'BRL', 'Brazilian Real', 'R$', 2, false),
       (24, 'BSD', 'Bahamian Dollar', '$', 2, false),
       (25, 'BTN', 'Bhutanese Ngultrum', 'Nu.', 2, false),
       (26, 'BWP', 'Botswana Pula', 'P', 2, false),
       (27, 'BYN', 'Belarusian Ruble', 'Br', 2, false),
       (28, 'BZD', 'Belize Dollar', 'BZ$', 2, false),
       (29, 'CAD', 'Canadian Dollar', '$', 2, false),
       (30, 'CDF', 'Congolese Franc', 'FC', 2, false),
       (31, 'CHF', 'Swiss Franc', 'CHF', 2, false),
       (32, 'CLP', 'Chilean Peso', '$', 0, false),
       (33, 'CNY', 'Chinese Yuan', '¥', 2, false),
       (34, 'COP', 'Colombian Peso', '$', 2, false),
       (35, 'CRC', 'Costa Rican Colon', '₡', 2, false),
       (36, 'CUP', 'Cuban Peso', '$', 2, false),
       (37, 'CVE', 'Cape Verdean Escudo', '$', 2, false),
       (38, 'CZK', 'Czech Koruna', 'Kč', 2, false),
       (39, 'DJF', 'Djiboutian Franc', 'Fdj', 0, false),
       (40, 'DKK', 'Danish Krone', 'kr', 2, false),
       (41, 'DOP', 'Dominican Peso', 'RD$', 2, false),
       (42, 'DZD', 'Algerian Dinar', 'د.ج', 2, false),
       (43, 'EGP', 'Egyptian Pound', '£', 2, false),
       (44, 'ERN', 'Eritrean Nakfa', 'Nfk', 2, false),
       (45, 'ETB', 'Ethiopian Birr', 'Br', 2, false),
       (46, 'FJD', 'Fiji Dollar', '$', 2, false),
       (47, 'FKP', 'Falkland Islands Pound', '£', 2, false),
       (48, 'GBP', 'Pound Sterling', '£', 2, false),
       (49, 'GEL', 'Georgian Lari', '₾', 2, false),
       (50, 'GHS', 'Ghanaian Cedi', 'GH₵', 2, false),
       (51, 'GIP', 'Gibraltar Pound', '£', 2, false),
       (52, 'GMD', 'Gambian Dalasi', 'D', 2, false),
       (53, 'GNF', 'Guinean Franc', 'FG', 0, false),
       (54, 'GTQ', 'Guatemalan Quetzal', 'Q', 2, false),
       (55, 'GYD', 'Guyanese Dollar', '$', 2, false),
       (56, 'HKD', 'Hong Kong Dollar', '$', 2, false),
       (57, 'HNL', 'Honduran Lempira', 'L', 2, false),
       (58, 'HTG', 'Haitian Gourde', 'G', 2, false),
       (59, 'HUF', 'Hungarian Forint', 'Ft', 2, false),
       (60, 'IDR', 'Indonesian Rupiah', 'Rp', 2, false),
       (61, 'ILS', 'Israeli New Shekel', '₪', 2, false),
       (62, 'INR', 'Indian Rupee', '₹', 2, false),
       (63, 'IQD', 'Iraqi Dinar', 'ع.د', 3, false),
       (64, 'IRR', 'Iranian Rial', '﷼', 2, false),
       (65, 'ISK', 'Icelandic Króna', 'kr', 0, false),
       (66, 'JMD', 'Jamaican Dollar', 'J$', 2, false),
       (67, 'JOD', 'Jordanian Dinar', 'د.ا', 3, false),
       (68, 'JPY', 'Japanese Yen', '¥', 0, false),
       (69, 'KES', 'Kenyan Shilling', 'KSh', 2, false),
       (70, 'KGS', 'Kyrgyzstani Som', 'с', 2, false),
       (71, 'KHR', 'Cambodian Riel', '៛', 2, false),
       (72, 'KMF', 'Comorian Franc', 'CF', 0, false),
       (73, 'KPW', 'North Korean Won', '₩', 2, false),
       (74, 'KRW', 'South Korean Won', '₩', 0, false),
       (75, 'KWD', 'Kuwaiti Dinar', 'د.ك', 3, false),
       (76, 'KYD', 'Cayman Islands Dollar', '$', 2, false),
       (77, 'KZT', 'Kazakhstani Tenge', '₸', 2, false),
       (78, 'LAK', 'Lao Kip', '₭', 2, false),
       (79, 'LBP', 'Lebanese Pound', 'ل.ل', 2, false),
       (80, 'LKR', 'Sri Lankan Rupee', 'Rs', 2, false),
       (81, 'LRD', 'Liberian Dollar', '$', 2, false),
       (82, 'LSL', 'Lesotho Loti', 'L', 2, false),
       (83, 'LYD', 'Libyan Dinar', 'ل.د', 3, false),
       (84, 'MAD', 'Moroccan Dirham', 'د.م.', 2, false),
       (85, 'MDL', 'Moldovan Leu', 'L', 2, false),
       (86, 'MGA', 'Malagasy Ariary', 'Ar', 2, false),
       (87, 'MKD', 'Macedonian Denar', 'ден', 2, false),
       (88, 'MMK', 'Myanmar Kyat', 'K', 2, false),
       (89, 'MNT', 'Mongolian Tögrög', '₮', 2, false),
       (90, 'MOP', 'Macanese Pataca', 'MOP$', 2, false),
       (91, 'MRU', 'Mauritanian Ouguiya', 'UM', 2, false),
       (92, 'MUR', 'Mauritian Rupee', '₨', 2, false),
       (93, 'MVR', 'Maldivian Rufiyaa', 'Rf', 2, false),
       (94, 'MWK', 'Malawian Kwacha', 'MK', 2, false),
       (95, 'MXN', 'Mexican Peso', '$', 2, false),
       (96, 'MYR', 'Malaysian Ringgit', 'RM', 2, false),
       (97, 'MZN', 'Mozambican Metical', 'MT', 2, false),
       (98, 'NAD', 'Namibian Dollar', '$', 2, false),
       (99, 'NGN', 'Nigerian Naira', '₦', 2, false),
       (100, 'NIO', 'Nicaraguan Córdoba', 'C$', 2, false),
       (101, 'NOK', 'Norwegian Krone', 'kr', 2, false),
       (102, 'NPR', 'Nepalese Rupee', '₨', 2, false),
       (103, 'NZD', 'New Zealand Dollar', '$', 2, false),
       (104, 'OMR', 'Omani Rial', 'ر.ع.', 3, false),
       (105, 'PAB', 'Panamanian Balboa', 'B/.', 2, false),
       (106, 'PGK', 'Papua New Guinean Kina', 'K', 2, false),
       (107, 'PHP', 'Philippine Peso', '₱', 2, false),
       (108, 'PKR', 'Pakistani Rupee', '₨', 2, false),
       (109, 'PLN', 'Polish Złoty', 'zł', 2, false),
       (110, 'PYG', 'Paraguayan Guaraní', '₲', 0, false),
       (111, 'QAR', 'Qatari Riyal', 'ر.ق', 2, false),
       (112, 'RON', 'Romanian Leu', 'lei', 2, false),
       (113, 'RSD', 'Serbian Dinar', 'дин.', 2, false),
       (114, 'RUB', 'Russian Ruble', '₽', 2, false),
       (115, 'RWF', 'Rwandan Franc', 'FRw', 0, false),
       (116, 'SAR', 'Saudi Riyal', 'ر.س', 2, false),
       (117, 'SBD', 'Solomon Islands Dollar', '$', 2, false),
       (118, 'SCR', 'Seychellois Rupee', '₨', 2, false),
       (119, 'SDG', 'Sudanese Pound', 'ج.س.', 2, false),
       (120, 'SEK', 'Swedish Krona', 'kr', 2, false),
       (121, 'SGD', 'Singapore Dollar', '$', 2, false),
       (122, 'SHP', 'Saint Helena Pound', '£', 2, false),
       (123, 'SLE', 'Sierra Leonean Leone', 'Le', 2, false),
       (124, 'SOS', 'Somali Shilling', 'Sh', 2, false),
       (125, 'SRD', 'Surinamese Dollar', '$', 2, false),
       (126, 'SSP', 'South Sudanese Pound', '£', 2, false),
       (127, 'STN', 'São Tomé and Príncipe Dobra', 'Db', 2, false),
       (128, 'SVC', 'Salvadoran Colón', '₡', 2, false),
       (129, 'SYP', 'Syrian Pound', '£', 2, false),
       (130, 'SZL', 'Swazi Lilangeni', 'L', 2, false),
       (131, 'THB', 'Thai Baht', '฿', 2, false),
       (132, 'TJS', 'Tajikistani Somoni', 'ЅМ', 2, false),
       (133, 'TMT', 'Turkmenistan Manat', 'm', 2, false),
       (134, 'TND', 'Tunisian Dinar', 'د.ت', 3, false),
       (135, 'TOP', 'Tongan Paʻanga', 'T$', 2, false),
       (136, 'TRY', 'Turkish Lira', '₺', 2, false),
       (137, 'TTD', 'Trinidad and Tobago Dollar', 'TT$', 2, false),
       (138, 'TWD', 'New Taiwan Dollar', 'NT$', 2, false),
       (139, 'TZS', 'Tanzanian Shilling', 'Sh', 2, false),
       (140, 'UAH', 'Ukrainian Hryvnia', '₴', 2, false),
       (141, 'UGX', 'Ugandan Shilling', 'USh', 0, false),
       (142, 'UYU', 'Uruguayan Peso', '$U', 2, false),
       (143, 'UZS', 'Uzbekistani Som', 'so''m', 2, false),
       (144, 'VES', 'Venezuelan Bolívar Soberano', 'Bs.S', 2, false),
       (145, 'VND', 'Vietnamese Đồng', '₫', 0, false),
       (146, 'VUV', 'Vanuatu Vatu', 'VT', 0, false),
       (147, 'WST', 'Samoan Tala', 'WS$', 2, false),
       (148, 'XAF', 'Central African CFA Franc', 'FCFA', 0, false),
       (149, 'XCD', 'East Caribbean Dollar', '$', 2, false),
       (150, 'XOF', 'West African CFA Franc', 'CFA', 0, false),
       (151, 'XPF', 'CFP Franc', '₣', 0, false),
       (152, 'YER', 'Yemeni Rial', '﷼', 2, false),
       (153, 'ZAR', 'South African Rand', 'R', 2, false),
       (154, 'ZMW', 'Zambian Kwacha', 'ZK', 2, false),
       (155, 'ZWL', 'Zimbabwean Dollar', 'Z$', 2, false);
