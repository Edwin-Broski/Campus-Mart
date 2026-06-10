-- ======================================
-- 1. Categories Table
-- ======================================
create table public.categories (
  id bigint generated always as identity not null,
  name text not null,
  icon_url text not null,
  bg_color text null,
  constraint categories_pkey primary key (id),
  constraint categories_name_key unique (name)
) TABLESPACE pg_default;

-- ======================================
-- 2. Users Table
-- ======================================
create table public.users (
  user_id uuid not null,
  email text not null,
  full_name text not null,
  campus_location text not null,
  phone_number text null,
  profile_photo text null,
  join_date timestamp with time zone null default now(),
  role text null default 'buyer'::text,
  constraint users_pkey primary key (user_id),
  constraint users_email_key unique (email),
  constraint users_user_id_fkey foreign KEY (user_id) references auth.users (id) on delete CASCADE,
  constraint users_role_check check (
    (
      role = any (
        array['buyer'::text, 'seller'::text, 'both'::text]
      )
    )
  )
) TABLESPACE pg_default;

-- ======================================
-- 3. Sellers Table
-- ======================================
create table public.sellers (
  user_id uuid not null,
  store_name text not null,
  store_description text null,
  category text not null,
  whatsapp_number text null,
  instagram_handle text null,
  twitter_handle text null,
  rating numeric(3, 2) null default 0,
  is_verified boolean null default false,
  tagline text null,
  constraint sellers_pkey primary key (user_id),
  constraint sellers_user_id_fkey foreign KEY (user_id) references users (user_id) on delete CASCADE,
  constraint sellers_rating_check check (
    (
      (rating >= (0)::numeric)
      and (rating <= (5)::numeric)
    )
  )
) TABLESPACE pg_default;

-- ======================================
-- 4. Row Level Security (RLS) Policies
-- IMPORTANT: Run these to allow the app to sync data!
-- ======================================

-- Users Table Policies
ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Enable read access for all users" ON public.users
    FOR SELECT USING (true);

CREATE POLICY "Enable insert for authenticated users only" ON public.users
    FOR INSERT TO authenticated WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Enable update for users based on user_id" ON public.users
    FOR UPDATE TO authenticated USING (auth.uid() = user_id);

-- Sellers Table Policies
ALTER TABLE public.sellers ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Enable read access for all sellers" ON public.sellers
    FOR SELECT USING (true);

CREATE POLICY "Enable insert for authenticated sellers only" ON public.sellers
    FOR INSERT TO authenticated WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Enable update for sellers based on user_id" ON public.sellers
    FOR UPDATE TO authenticated USING (auth.uid() = user_id);

-- ======================================
-- 5. Admin Dashboard Database Setup
-- ======================================

CREATE TABLE IF NOT EXISTS admins (
    aid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    full_name VARCHAR(255),
    role VARCHAR(50) DEFAULT 'admin',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

INSERT INTO admins (username, password, email, full_name, role)
VALUES ('admin', 'admin123', 'admin@campusmart.com', 'Campus Mart Admin', 'admin')
ON CONFLICT (username) DO NOTHING;

-- ======================================
-- 6. Support & Logs Tables
-- ======================================

CREATE TABLE IF NOT EXISTS system_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    log_type VARCHAR(100),
    message TEXT,
    status VARCHAR(50), -- success, error, warning
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS product_views (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL,
    seller_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    buyer_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    buyer_name VARCHAR(255) NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    product_image_url TEXT,
    viewed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
