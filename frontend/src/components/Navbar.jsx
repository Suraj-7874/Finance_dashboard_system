import { useContext } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';

function Navbar() {
  const { currentUser, logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className='navbar navbar-expand-lg bg-body-tertiary border-bottom'>
      <div className='container'>
        <Link className='navbar-brand fw-bold' to='/'>Finance Dashboard</Link>
        <button className='navbar-toggler' type='button' data-bs-toggle='collapse' data-bs-target='#nav'>
          <span className='navbar-toggler-icon' />
        </button>
        <div className='collapse navbar-collapse mt-3 mt-lg-0' id='nav'>
          <ul className='navbar-nav me-auto'>
            <li className='nav-item'><NavLink className='nav-link' to='/'>Dashboard</NavLink></li>
            <li className='nav-item'><NavLink className='nav-link' to='/records'>Records</NavLink></li>
            {currentUser?.role === 'ADMIN' && (
              <li className='nav-item'><NavLink className='nav-link' to='/users'>Users</NavLink></li>
            )}
          </ul>
          <div className='d-flex flex-column flex-lg-row gap-2 gap-lg-3 align-items-start align-items-lg-center mt-3 mt-lg-0'>
            <span className='text-muted small'>
              {currentUser ? `${currentUser.username} (${currentUser.role})` : 'No user'}
            </span>
            {currentUser && <button onClick={handleLogout} className='btn btn-outline-danger btn-sm'>Logout</button>}
          </div>
        </div>
      </div>
    </nav>
  );
}

export default Navbar;
