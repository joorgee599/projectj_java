import mysql.connector

DB_CONFIG = {
    "host": "localhost",
    "port": 3306,
    "database": "projectJ",
    "user": "root",
    "password": "",
}

def review_clients():
    print("=" * 70)
    print("Clients Table Review")
    print("=" * 70)
    print()
    
    try:
        connection = mysql.connector.connect(**DB_CONFIG)
        cursor = connection.cursor(dictionary=True)
        
        # Check if clients table exists
        cursor.execute("SHOW TABLES LIKE 'clients'")
        if not cursor.fetchone():
            print("❌ Clients table does NOT exist in database")
            print("\nSearching for similar tables...")
            cursor.execute("SHOW TABLES")
            tables = [list(row.values())[0] for row in cursor.fetchall()]
            matching = [t for t in tables if 'client' in t.lower() or 'customer' in t.lower()]
            if matching:
                print("Found similar tables:", matching)
            else:
                print("No client-related tables found")
            return
        
        # Describe clients table
        print("✅ CLIENTS TABLE STRUCTURE:")
        print("-" * 70)
        cursor.execute("DESCRIBE clients")
        clients_cols = cursor.fetchall()
        for col in clients_cols:
            nullable = "NULL" if col['Null'] == 'YES' else "NOT NULL"
            key = f" [{col['Key']}]" if col['Key'] else ""
            default = f" DEFAULT {col['Default']}" if col['Default'] else ""
            extra = f" {col['Extra']}" if col['Extra'] else ""
            print(f"  {col['Field']:<20} {col['Type']:<25} {nullable:<10}{key}{default}{extra}")
        
        # Count records
        cursor.execute("SELECT COUNT(*) as count FROM clients")
        count = cursor.fetchone()['count']
        print(f"\n  Total records: {count}")
        
        # Sample data
        if count > 0:
            cursor.execute("SELECT * FROM clients LIMIT 5")
            sample = cursor.fetchall()
            print("\n  Sample data:")
            for client in sample:
                print(f"    {client}")
        
        print("\n" + "=" * 70)
        print("ROLES FOR CLIENTS:")
        print("-" * 70)
        cursor.execute("SELECT * FROM auth_roles WHERE name LIKE '%client%' OR name LIKE '%Client%'")
        roles = cursor.fetchall()
        if roles:
            for role in roles:
                print(f"  ID {role['id']}: {role['name']} - {role['description']}")
        else:
            print("  ⚠️  No 'Cliente' or 'Client' role found!")
            print("\n  All available roles:")
            cursor.execute("SELECT * FROM auth_roles")
            all_roles = cursor.fetchall()
            for role in all_roles:
                print(f"    ID {role['id']}: {role['name']} - {role['description']}")
        
        cursor.close()
        connection.close()
        
    except mysql.connector.Error as err:
        print(f"❌ Database Error: {err}")
    except Exception as e:
        print(f"❌ Error: {e}")

if __name__ == "__main__":
    review_clients()
