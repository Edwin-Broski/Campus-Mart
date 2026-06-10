-- Enable RLS and add policies for users table
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Allow all to view users" ON users
    FOR SELECT USING (true);
-- Enable RLS and add policies for sellers table  
ALTER TABLE sellers ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Allow all to view sellers" ON sellers
    FOR SELECT USING (true);
