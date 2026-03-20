import mysql.connector

DB_CONFIG = {
    "host": "localhost",
    "port": 3306,
    "database": "projectJ",
    "user": "root",
    "password": "",
}

def setup_client_role():
    print("=" * 70)
    print("Setting up CLIENT Role")
    print("=" * 70)
    
    try:
        connection = mysql.connector.connect(**DB_CONFIG)
        cursor = connection.cursor(dictionary=True)
        
        # Check if CLIENT role exists
        cursor.execute("SELECT * FROM auth_roles WHERE name = 'CLIENT'")
        client_role = cursor.fetchone()
        
        if client_role:
            print(f"✅ CLIENT role already exists:")
            print(f"   ID: {client_role['id']}")
            print(f"   Name: {client_role['name']}")
            print(f"   Description: {client_role['description']}")
        else:
            print("⚠️  CLIENT role does not exist. Creating...")
            cursor.execute("""
                INSERT INTO auth_roles (name, description) 
                VALUES ('CLIENT', 'Client role with view-only access to their purchases')
            """)
            connection.commit()
            print("✅ CLIENT role created successfully!")
            
            # Fetch the created role
            cursor.execute("SELECT * FROM auth_roles WHERE name = 'CLIENT'")
            client_role = cursor.fetchone()
            print(f"   ID: {client_role['id']}")
            print(f"   Name: {client_role['name']}")
        
        print("\n" + "=" * 70)
        print("All Available Roles:")
        print("-" * 70)
        cursor.execute("SELECT * FROM auth_roles")
        roles = cursor.fetchall()
        for role in roles:
            print(f"  ID {role['id']}: {role['name']:<15} - {role['description']}")
        
        cursor.close()
        connection.close()
        
    except mysql.connector.Error as err:
        print(f"❌ Database Error: {err}")
    except Exception as e:
        print(f"❌ Error: {e}")

if __name__ == "__main__":
    setup_client_role()
