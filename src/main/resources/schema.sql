-- 用户账号表，保存登录账号、基础偏好与用户级默认配置
create table if not exists users (
    id uuid primary key, -- 用户主键，后端生成的稳定 UUID
    email varchar(255) not null unique, -- 用户邮箱，作为登录账号，全局唯一
    password_hash varchar(255) not null, -- 密码哈希值，不保存明文密码
    display_name varchar(100), -- 用户展示名称，可为空
    base_currency varchar(8) not null default 'CNY', -- 用户默认本位币，例如 CNY、USD、HKD、EUR
    created_at timestamptz not null, -- 服务端创建时间
    updated_at timestamptz not null -- 服务端最后更新时间
);

-- 刷新令牌表，用于维持登录态与刷新 access token
create table if not exists refresh_tokens (
    id uuid primary key, -- 刷新令牌记录主键，后端生成的 UUID
    user_id uuid not null, -- 所属用户 ID，由业务层校验用户关系
    token_hash varchar(255) not null unique, -- 刷新令牌哈希值，不保存明文 token
    expires_at timestamptz not null, -- 刷新令牌过期时间
    revoked_at timestamptz, -- 刷新令牌吊销时间，为空表示未主动吊销
    created_at timestamptz not null -- 刷新令牌创建时间
);

-- 资产账户表，保存现金、存款、基金、股票等资产账户
create table if not exists asset_accounts (
    id uuid primary key, -- 资产账户后端主键，后端生成的 UUID
    user_id uuid not null, -- 所属用户 ID，由业务层校验用户关系
    client_uid varchar(64) not null, -- 客户端生成的稳定 UUID，对应 SwiftData 模型 uid
    name varchar(120) not null, -- 资产账户名称，例如招商银行活期、支付宝余额
    type varchar(40) not null, -- 资产类型，对应客户端 AssetType raw value
    platform varchar(120) not null default '', -- 资产所在平台或机构，例如招商银行、支付宝、券商名称
    currency varchar(8) not null, -- 资产币种，例如 CNY、USD、HKD、EUR
    amount decimal(20, 4) not null, -- 资产金额，使用 decimal 避免浮点精度问题
    share_count decimal(20, 6), -- 份额或持仓数量，适用于基金、股票等资产，可为空
    risk varchar(20) not null, -- 风险等级，对应客户端 RiskLevel raw value
    liquidity varchar(20) not null, -- 流动性等级，对应客户端 LiquidityLevel raw value
    note text not null default '', -- 资产备注
    client_updated_at timestamptz not null, -- 客户端最后编辑时间，用于同步冲突判断
    created_at timestamptz not null, -- 服务端创建时间
    updated_at timestamptz not null, -- 服务端最后更新时间，用于增量同步游标查询
    deleted_at timestamptz, -- 软删除时间，为空表示未删除
    version int not null default 1, -- 服务端版本号，用于乐观同步与冲突判断
    unique(user_id, client_uid) -- 同一用户下客户端 uid 唯一
);

-- 负债账户表，保存信用卡、房贷、消费贷、个人借款等负债
create table if not exists liability_accounts (
    id uuid primary key, -- 负债账户后端主键，后端生成的 UUID
    user_id uuid not null, -- 所属用户 ID，由业务层校验用户关系
    client_uid varchar(64) not null, -- 客户端生成的稳定 UUID，对应 SwiftData 模型 uid
    name varchar(120) not null, -- 负债账户名称，例如信用卡账单、房贷
    type varchar(40) not null, -- 负债类型，对应客户端 LiabilityType raw value
    currency varchar(8) not null, -- 负债币种，例如 CNY、USD、HKD、EUR
    amount decimal(20, 4) not null, -- 负债金额，使用 decimal 避免浮点精度问题
    due_date date, -- 到期日或还款日，可为空
    note text not null default '', -- 负债备注
    client_updated_at timestamptz not null, -- 客户端最后编辑时间，用于同步冲突判断
    created_at timestamptz not null, -- 服务端创建时间
    updated_at timestamptz not null, -- 服务端最后更新时间，用于增量同步游标查询
    deleted_at timestamptz, -- 软删除时间，为空表示未删除
    version int not null default 1, -- 服务端版本号，用于乐观同步与冲突判断
    unique(user_id, client_uid) -- 同一用户下客户端 uid 唯一
);

-- 净资产快照表，保存某一时点的资产、负债与净资产汇总
create table if not exists net_worth_snapshots (
    id uuid primary key, -- 净资产快照后端主键，后端生成的 UUID
    user_id uuid not null, -- 所属用户 ID，由业务层校验用户关系
    client_uid varchar(64) not null, -- 客户端生成的稳定 UUID，对应 SwiftData 模型 uid
    snapshot_date timestamptz not null, -- 快照日期或快照生成时间
    total_assets decimal(20, 4) not null, -- 快照时点总资产金额
    total_liabilities decimal(20, 4) not null, -- 快照时点总负债金额
    net_worth decimal(20, 4) not null, -- 快照时点净资产金额，通常等于总资产减总负债
    currency varchar(8) not null, -- 快照汇总币种，例如 CNY
    note text not null default '', -- 快照备注
    client_updated_at timestamptz not null, -- 客户端最后编辑时间，用于同步冲突判断
    created_at timestamptz not null, -- 服务端创建时间
    updated_at timestamptz not null, -- 服务端最后更新时间，用于增量同步游标查询
    deleted_at timestamptz, -- 软删除时间，为空表示未删除
    version int not null default 1, -- 服务端版本号，用于乐观同步与冲突判断
    unique(user_id, client_uid) -- 同一用户下客户端 uid 唯一
);

-- 快照明细表，保存净资产快照中的资产或负债明细
create table if not exists snapshot_items (
    id uuid primary key, -- 快照明细后端主键，后端生成的 UUID
    user_id uuid not null, -- 所属用户 ID，由业务层校验用户关系
    snapshot_client_uid varchar(64) not null, -- 所属快照的客户端稳定 UUID，由业务层校验快照关系
    client_uid varchar(64) not null, -- 客户端生成的稳定 UUID，对应 SwiftData 模型 uid
    source_name varchar(120) not null, -- 明细来源名称，例如资产账户名或负债账户名
    amount decimal(20, 4) not null, -- 明细金额，使用 decimal 避免浮点精度问题
    category varchar(80) not null, -- 明细分类，例如现金、基金、信用卡等
    risk varchar(20) not null, -- 风险等级，对应客户端 RiskLevel raw value
    liquidity varchar(20) not null, -- 流动性等级，对应客户端 LiquidityLevel raw value
    is_liability boolean not null, -- 是否为负债明细，true 表示负债，false 表示资产
    created_at timestamptz not null, -- 服务端创建时间
    updated_at timestamptz not null, -- 服务端最后更新时间，用于增量同步游标查询
    unique(user_id, client_uid) -- 同一用户下客户端 uid 唯一
);

-- 分析报告表，保存 AI 复盘、月度报告等 Markdown 报告内容
create table if not exists reports (
    id uuid primary key, -- 报告后端主键，后端生成的 UUID
    user_id uuid not null, -- 所属用户 ID，由业务层校验用户关系
    client_uid varchar(64) not null, -- 客户端生成的稳定 UUID，对应 SwiftData 模型 uid
    title varchar(160) not null, -- 报告标题
    report_type varchar(40) not null, -- 报告类型，例如 monthly、ai_review、custom
    markdown text not null, -- 报告正文，Markdown 格式
    summary_json jsonb, -- 报告结构化摘要，JSONB 格式，可为空
    generated_at timestamptz not null, -- 报告生成时间
    client_updated_at timestamptz not null, -- 客户端最后编辑时间，用于同步冲突判断
    created_at timestamptz not null, -- 服务端创建时间
    updated_at timestamptz not null, -- 服务端最后更新时间，用于增量同步游标查询
    deleted_at timestamptz, -- 软删除时间，为空表示未删除
    version int not null default 1, -- 服务端版本号，用于乐观同步与冲突判断
    unique(user_id, client_uid) -- 同一用户下客户端 uid 唯一
);

create index if not exists idx_asset_accounts_sync on asset_accounts(user_id, updated_at, deleted_at);
create index if not exists idx_liability_accounts_sync on liability_accounts(user_id, updated_at, deleted_at);
create index if not exists idx_net_worth_snapshots_sync on net_worth_snapshots(user_id, updated_at, deleted_at);
create index if not exists idx_refresh_tokens_user on refresh_tokens(user_id);
create index if not exists idx_snapshot_items_sync on snapshot_items(user_id, updated_at);
create index if not exists idx_snapshot_items_snapshot on snapshot_items(user_id, snapshot_client_uid);
create index if not exists idx_reports_sync on reports(user_id, updated_at, deleted_at);

comment on table users is '用户账号表，保存登录账号、基础偏好与用户级默认配置';
comment on column users.id is '用户主键，后端生成的稳定 UUID';
comment on column users.email is '用户邮箱，作为登录账号，全局唯一';
comment on column users.password_hash is '密码哈希值，不保存明文密码';
comment on column users.display_name is '用户展示名称，可为空';
comment on column users.base_currency is '用户默认本位币，例如 CNY、USD、HKD、EUR';
comment on column users.created_at is '服务端创建时间';
comment on column users.updated_at is '服务端最后更新时间';

comment on table refresh_tokens is '刷新令牌表，用于维持登录态与刷新 access token';
comment on column refresh_tokens.id is '刷新令牌记录主键，后端生成的 UUID';
comment on column refresh_tokens.user_id is '所属用户 ID，由业务层校验用户关系';
comment on column refresh_tokens.token_hash is '刷新令牌哈希值，不保存明文 token';
comment on column refresh_tokens.expires_at is '刷新令牌过期时间';
comment on column refresh_tokens.revoked_at is '刷新令牌吊销时间，为空表示未主动吊销';
comment on column refresh_tokens.created_at is '刷新令牌创建时间';

comment on table asset_accounts is '资产账户表，保存现金、存款、基金、股票等资产账户';
comment on column asset_accounts.id is '资产账户后端主键，后端生成的 UUID';
comment on column asset_accounts.user_id is '所属用户 ID，由业务层校验用户关系';
comment on column asset_accounts.client_uid is '客户端生成的稳定 UUID，对应 SwiftData 模型 uid';
comment on column asset_accounts.name is '资产账户名称，例如招商银行活期、支付宝余额';
comment on column asset_accounts.type is '资产类型，对应客户端 AssetType raw value';
comment on column asset_accounts.platform is '资产所在平台或机构，例如招商银行、支付宝、券商名称';
comment on column asset_accounts.currency is '资产币种，例如 CNY、USD、HKD、EUR';
comment on column asset_accounts.amount is '资产金额，使用 decimal 避免浮点精度问题';
comment on column asset_accounts.share_count is '份额或持仓数量，适用于基金、股票等资产，可为空';
comment on column asset_accounts.risk is '风险等级，对应客户端 RiskLevel raw value';
comment on column asset_accounts.liquidity is '流动性等级，对应客户端 LiquidityLevel raw value';
comment on column asset_accounts.note is '资产备注';
comment on column asset_accounts.client_updated_at is '客户端最后编辑时间，用于同步冲突判断';
comment on column asset_accounts.created_at is '服务端创建时间';
comment on column asset_accounts.updated_at is '服务端最后更新时间，用于增量同步游标查询';
comment on column asset_accounts.deleted_at is '软删除时间，为空表示未删除';
comment on column asset_accounts.version is '服务端版本号，用于乐观同步与冲突判断';

comment on table liability_accounts is '负债账户表，保存信用卡、房贷、消费贷、个人借款等负债';
comment on column liability_accounts.id is '负债账户后端主键，后端生成的 UUID';
comment on column liability_accounts.user_id is '所属用户 ID，由业务层校验用户关系';
comment on column liability_accounts.client_uid is '客户端生成的稳定 UUID，对应 SwiftData 模型 uid';
comment on column liability_accounts.name is '负债账户名称，例如信用卡账单、房贷';
comment on column liability_accounts.type is '负债类型，对应客户端 LiabilityType raw value';
comment on column liability_accounts.currency is '负债币种，例如 CNY、USD、HKD、EUR';
comment on column liability_accounts.amount is '负债金额，使用 decimal 避免浮点精度问题';
comment on column liability_accounts.due_date is '到期日或还款日，可为空';
comment on column liability_accounts.note is '负债备注';
comment on column liability_accounts.client_updated_at is '客户端最后编辑时间，用于同步冲突判断';
comment on column liability_accounts.created_at is '服务端创建时间';
comment on column liability_accounts.updated_at is '服务端最后更新时间，用于增量同步游标查询';
comment on column liability_accounts.deleted_at is '软删除时间，为空表示未删除';
comment on column liability_accounts.version is '服务端版本号，用于乐观同步与冲突判断';

comment on table net_worth_snapshots is '净资产快照表，保存某一时点的资产、负债与净资产汇总';
comment on column net_worth_snapshots.id is '净资产快照后端主键，后端生成的 UUID';
comment on column net_worth_snapshots.user_id is '所属用户 ID，由业务层校验用户关系';
comment on column net_worth_snapshots.client_uid is '客户端生成的稳定 UUID，对应 SwiftData 模型 uid';
comment on column net_worth_snapshots.snapshot_date is '快照日期或快照生成时间';
comment on column net_worth_snapshots.total_assets is '快照时点总资产金额';
comment on column net_worth_snapshots.total_liabilities is '快照时点总负债金额';
comment on column net_worth_snapshots.net_worth is '快照时点净资产金额，通常等于总资产减总负债';
comment on column net_worth_snapshots.currency is '快照汇总币种，例如 CNY';
comment on column net_worth_snapshots.note is '快照备注';
comment on column net_worth_snapshots.client_updated_at is '客户端最后编辑时间，用于同步冲突判断';
comment on column net_worth_snapshots.created_at is '服务端创建时间';
comment on column net_worth_snapshots.updated_at is '服务端最后更新时间，用于增量同步游标查询';
comment on column net_worth_snapshots.deleted_at is '软删除时间，为空表示未删除';
comment on column net_worth_snapshots.version is '服务端版本号，用于乐观同步与冲突判断';

comment on table snapshot_items is '快照明细表，保存净资产快照中的资产或负债明细';
comment on column snapshot_items.id is '快照明细后端主键，后端生成的 UUID';
comment on column snapshot_items.user_id is '所属用户 ID，由业务层校验用户关系';
comment on column snapshot_items.snapshot_client_uid is '所属快照的客户端稳定 UUID，由业务层校验快照关系';
comment on column snapshot_items.client_uid is '客户端生成的稳定 UUID，对应 SwiftData 模型 uid';
comment on column snapshot_items.source_name is '明细来源名称，例如资产账户名或负债账户名';
comment on column snapshot_items.amount is '明细金额，使用 decimal 避免浮点精度问题';
comment on column snapshot_items.category is '明细分类，例如现金、基金、信用卡等';
comment on column snapshot_items.risk is '风险等级，对应客户端 RiskLevel raw value';
comment on column snapshot_items.liquidity is '流动性等级，对应客户端 LiquidityLevel raw value';
comment on column snapshot_items.is_liability is '是否为负债明细，true 表示负债，false 表示资产';
comment on column snapshot_items.created_at is '服务端创建时间';
comment on column snapshot_items.updated_at is '服务端最后更新时间，用于增量同步游标查询';

comment on table reports is '分析报告表，保存 AI 复盘、月度报告等 Markdown 报告内容';
comment on column reports.id is '报告后端主键，后端生成的 UUID';
comment on column reports.user_id is '所属用户 ID，由业务层校验用户关系';
comment on column reports.client_uid is '客户端生成的稳定 UUID，对应 SwiftData 模型 uid';
comment on column reports.title is '报告标题';
comment on column reports.report_type is '报告类型，例如 monthly、ai_review、custom';
comment on column reports.markdown is '报告正文，Markdown 格式';
comment on column reports.summary_json is '报告结构化摘要，JSONB 格式，可为空';
comment on column reports.generated_at is '报告生成时间';
comment on column reports.client_updated_at is '客户端最后编辑时间，用于同步冲突判断';
comment on column reports.created_at is '服务端创建时间';
comment on column reports.updated_at is '服务端最后更新时间，用于增量同步游标查询';
comment on column reports.deleted_at is '软删除时间，为空表示未删除';
comment on column reports.version is '服务端版本号，用于乐观同步与冲突判断';
