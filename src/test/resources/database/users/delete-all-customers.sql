DELETE u FROM users u
    LEFT JOIN roles r
       ON u.role_id = r.id
       WHERE r.name = 'CUSTOMER';
