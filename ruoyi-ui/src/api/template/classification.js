import request from "@/utils/request";

export function listClassications(classificationName) {
  return request({
    url: "/category/list",
    method: "get",
    params: {
      classificationName: classificationName,
    },
  });
}

export function addCategory(body) {
  return request({
    url: "/category/add",
    method: "post",
    data: body,
  });
}

export function updateCategory(form) {
  return request({
    url: "/category/update",
    method: "put",
    data: form,
  });
}

export function deleteCategory(categoryId) {
  return request({
    url: "/category/delete/" + categoryId,
    method: "delete",
  });
}
