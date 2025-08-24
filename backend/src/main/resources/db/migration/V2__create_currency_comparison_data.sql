CREATE TABLE currency_comparisons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DECIMAL(19,2) NOT NULL,
    is_standard_amount BOOLEAN NOT NULL DEFAULT FALSE,
    source_currency VARCHAR(3) NOT NULL,
    target_currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_amount_currency (amount, source_currency, target_currency),
    INDEX idx_expires_at (expires_at),
    INDEX idx_updated_at (updated_at),
    INDEX idx_standard_amount (is_standard_amount)
);

CREATE TABLE provider_rates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    currency_comparison_id BIGINT NOT NULL,
    provider VARCHAR(255) NOT NULL,
    rate DECIMAL(19,6),
    fee DECIMAL(19,2),
    logo_url TEXT,
    FOREIGN KEY (currency_comparison_id) REFERENCES currency_comparisons(id) ON DELETE CASCADE,
    INDEX idx_currency_comparison_id (currency_comparison_id),
    INDEX idx_provider (provider)
);
