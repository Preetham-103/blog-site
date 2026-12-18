import { Routes } from '@angular/router';
import { Home } from './components/home/home';
import { Login } from './components/login/login';
import { Register } from './components/register/register';
import { BlogList } from './components/blog-list/blog-list';
import { BlogDetails } from './components/blog-details/blog-details';
import { CreateBlog } from './components/create-blog/create-blog';
import { MyBlogs } from './components/my-blogs/my-blogs';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'blogs', component: BlogList },
  { path: 'blogs/:id', component: BlogDetails },
  { path: 'create-blog', component: CreateBlog },
  { path: 'my-blogs', component: MyBlogs },
  { path: '**', redirectTo: '' }
];
