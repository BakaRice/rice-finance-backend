create table if not exists users (
    id uuid primary key,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    display_name varchar(100),
    base_currency varchar(8) not null default 'CNY',
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table if not exists refresh_tokens (
    id uuid primary key,
    user_id uuid not null,
    token_hash varchar(255) not null unique,
    expires_at timestamptz not null,
    revoked_at timestamptz,
    created_at timestamptz not null
);

create table if not exists asset_accounts (
    id uuid primary key,
    user_id uuid not null,
    client_uid varchar(64) not null,
    name varchar(120) not null,
    type varchar(40) not null,
    platform varchar(120) not null default '',
    currency varchar(8) not null,
    amount decimal(20, 4) not null,
    share_count decimal(20, 6),
    risk varchar(20) not null,
    liquidity varchar(20) not null,
    note text not null default '',
    client_updated_at timestamptz not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    deleted_at timestamptz,
    version int not null default 1,
    unique(user_id, client_uid)
);

create table if not exists liability_accounts (
    id uuid primary key,
    user_id uuid not null,
    client_uid varchar(64) not null,
    name varchar(120) not null,
    type varchar(40) not null,
    currency varchar(8) not null,
    amount decimal(20, 4) not null,
    due_date date,
    note text not null default '',
    client_updated_at timestamptz not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    deleted_at timestamptz,
    version int not null default 1,
    unique(user_id, client_uid)
);

create table if not exists net_worth_snapshots (
    id uuid primary key,
    user_id uuid not null,
    client_uid varchar(64) not null,
    snapshot_date timestamptz not null,
    total_assets decimal(20, 4) not null,
    total_liabilities decimal(20, 4) not null,
    net_worth decimal(20, 4) not null,
    currency varchar(8) not null,
    note text not null default '',
    client_updated_at timestamptz not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    deleted_at timestamptz,
    version int not null default 1,
    unique(user_id, client_uid)
);

create table if not exists snapshot_items (
    id uuid primary key,
    user_id uuid not null,
    snapshot_id uuid not null,
    client_uid varchar(64) not null,
    source_name varchar(120) not null,
    amount decimal(20, 4) not null,
    category varchar(80) not null,
    risk varchar(20) not null,
    liquidity varchar(20) not null,
    is_liability boolean not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    unique(user_id, client_uid)
);

create table if not exists reports (
    id uuid primary key,
    user_id uuid not null,
    client_uid varchar(64) not null,
    title varchar(160) not null,
    report_type varchar(40) not null,
    markdown text not null,
    summary_json jsonb,
    generated_at timestamptz not null,
    client_updated_at timestamptz not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    deleted_at timestamptz,
    version int not null default 1,
    unique(user_id, client_uid)
);

create index if not exists idx_asset_accounts_sync on asset_accounts(user_id, updated_at, deleted_at);
create index if not exists idx_liability_accounts_sync on liability_accounts(user_id, updated_at, deleted_at);
create index if not exists idx_net_worth_snapshots_sync on net_worth_snapshots(user_id, updated_at, deleted_at);
create index if not exists idx_refresh_tokens_user on refresh_tokens(user_id);
create index if not exists idx_snapshot_items_sync on snapshot_items(user_id, updated_at);
create index if not exists idx_snapshot_items_snapshot on snapshot_items(snapshot_id);
create index if not exists idx_reports_sync on reports(user_id, updated_at, deleted_at);
