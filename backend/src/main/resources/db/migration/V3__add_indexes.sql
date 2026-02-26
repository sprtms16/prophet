CREATE INDEX idx_subscription_guild ON apartment_subscription (guild_id);
CREATE INDEX idx_subscription_user ON apartment_subscription (user_id);
CREATE INDEX idx_subscription_active ON apartment_subscription (active);
CREATE INDEX idx_blacklist_user ON blacklisted_user (user_id);
CREATE INDEX idx_blacklist_expires ON blacklisted_user (expires_at);
